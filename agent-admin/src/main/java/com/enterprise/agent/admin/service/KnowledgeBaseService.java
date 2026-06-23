package com.enterprise.agent.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.agent.admin.dto.knowledge.ChunkPreviewResponse;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeBaseCreateRequest;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeBaseResponse;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeDocumentResponse;
import com.enterprise.agent.admin.dto.knowledge.RetrievalTestRequest;
import com.enterprise.agent.admin.entity.KnowledgeBase;
import com.enterprise.agent.admin.entity.KnowledgeDocument;
import com.enterprise.agent.admin.mapper.KnowledgeBaseMapper;
import com.enterprise.agent.admin.mapper.KnowledgeDocumentMapper;
import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.rag.config.RagProperties;
import com.enterprise.agent.rag.model.DocumentType;
import com.enterprise.agent.rag.model.RetrievalRequest;
import com.enterprise.agent.rag.model.RetrievalResult;
import com.enterprise.agent.rag.model.SplitConfig;
import com.enterprise.agent.rag.service.DocumentVectorizationService;
import com.enterprise.agent.rag.service.KnowledgeRetrievalService;
import com.enterprise.agent.rag.store.KnowledgeChunkRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

/**
 * 知识库业务服务。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final KnowledgeDocumentMapper knowledgeDocumentMapper;
    private final DocumentVectorizationService vectorizationService;
    private final KnowledgeRetrievalService retrievalService;
    private final KnowledgeChunkRepository chunkRepository;
    private final RagProperties ragProperties;
    private final ObjectMapper objectMapper;

    @Transactional
    public KnowledgeBaseResponse create(KnowledgeBaseCreateRequest request, Long userId) {
        Long exists = knowledgeBaseMapper.selectCount(new LambdaQueryWrapper<KnowledgeBase>()
                .eq(KnowledgeBase::getKbCode, request.getKbCode()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.KB_CODE_EXISTS);
        }

        KnowledgeBase kb = new KnowledgeBase();
        kb.setKbCode(request.getKbCode());
        kb.setName(request.getName());
        kb.setDescription(request.getDescription());
        kb.setEmbeddingModel(ragProperties.getDefaultEmbeddingModel());
        kb.setEmbeddingDimension(ragProperties.getEmbeddingDimension());
        kb.setSplitConfig(toSplitConfigJson(request.getChunkSize(), request.getChunkOverlap()));
        kb.setStatus("ACTIVE");
        kb.setDocumentCount(0);
        kb.setChunkCount(0);
        kb.setCreatedBy(userId);
        knowledgeBaseMapper.insert(kb);
        return toResponse(kb);
    }

    public List<KnowledgeBaseResponse> listAll() {
        return knowledgeBaseMapper.selectList(new LambdaQueryWrapper<KnowledgeBase>()
                        .orderByDesc(KnowledgeBase::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public KnowledgeBaseResponse getById(Long id) {
        return toResponse(getRequired(id));
    }

    public KnowledgeBase getRequired(Long id) {
        KnowledgeBase kb = knowledgeBaseMapper.selectById(id);
        if (kb == null) {
            throw new BizException(ErrorCode.KB_NOT_FOUND);
        }
        return kb;
    }

    public KnowledgeBase getRequiredByCode(String kbCode) {
        KnowledgeBase kb = knowledgeBaseMapper.selectOne(new LambdaQueryWrapper<KnowledgeBase>()
                .eq(KnowledgeBase::getKbCode, kbCode));
        if (kb == null) {
            throw new BizException(ErrorCode.KB_NOT_FOUND, "知识库不存在: " + kbCode);
        }
        return kb;
    }

    @Transactional
    public KnowledgeDocumentResponse uploadDocument(Long kbId, MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.DOCUMENT_UPLOAD_FAILED, "上传文件不能为空");
        }
        KnowledgeBase kb = getRequired(kbId);
        try {
            Path storageDir = Path.of(ragProperties.getStoragePath(), String.valueOf(kbId));
            Files.createDirectories(storageDir);

            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null
                    ? "unknown.txt" : file.getOriginalFilename());
            String hash = DigestUtils.md5DigestAsHex(file.getBytes());
            Path target = storageDir.resolve(System.currentTimeMillis() + "_" + originalName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            KnowledgeDocument document = new KnowledgeDocument();
            document.setKbId(kbId);
            document.setFileName(originalName);
            document.setFileType(DocumentType.fromFileName(originalName).name());
            document.setFileSize(file.getSize());
            document.setStoragePath(target.toString());
            document.setContentHash(hash);
            document.setVectorizeStatus("PROCESSING");
            document.setChunkCount(0);
            document.setCreatedBy(userId);
            knowledgeDocumentMapper.insert(document);

            SplitConfig splitConfig = parseSplitConfig(kb.getSplitConfig());
            DocumentType type = DocumentType.fromFileName(originalName);
            var chunks = vectorizationService.vectorize(
                    target, type, splitConfig, kbId, document.getId(), originalName);

            document.setVectorizeStatus("COMPLETED");
            document.setChunkCount(chunks.size());
            knowledgeDocumentMapper.updateById(document);

            kb.setDocumentCount(kb.getDocumentCount() + 1);
            kb.setChunkCount(chunkRepository.countByKbId(kbId));
            knowledgeBaseMapper.updateById(kb);

            return toDocumentResponse(document);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Document upload failed", ex);
            throw new BizException(ErrorCode.DOCUMENT_UPLOAD_FAILED, ex.getMessage());
        }
    }

    public List<KnowledgeDocumentResponse> listDocuments(Long kbId) {
        getRequired(kbId);
        return knowledgeDocumentMapper.selectList(new LambdaQueryWrapper<KnowledgeDocument>()
                        .eq(KnowledgeDocument::getKbId, kbId)
                        .orderByDesc(KnowledgeDocument::getCreatedAt))
                .stream()
                .map(this::toDocumentResponse)
                .toList();
    }

    public ChunkPreviewResponse previewChunks(Long kbId, Long documentId) {
        getRequired(kbId);
        KnowledgeDocument document = knowledgeDocumentMapper.selectById(documentId);
        if (document == null || !kbId.equals(document.getKbId())) {
            throw new BizException(ErrorCode.DOCUMENT_NOT_FOUND);
        }
        var chunks = chunkRepository.listByDocumentId(documentId);
        return ChunkPreviewResponse.builder()
                .documentId(documentId)
                .fileName(document.getFileName())
                .totalChunks(chunks.size())
                .chunks(chunks)
                .build();
    }

    public RetrievalResult testRetrieval(Long kbId, RetrievalTestRequest request) {
        getRequired(kbId);
        return retrievalService.retrieve(RetrievalRequest.builder()
                .kbId(kbId)
                .query(request.getQuery())
                .topK(request.getTopK() == null ? 5 : request.getTopK())
                .build());
    }

    private KnowledgeBaseResponse toResponse(KnowledgeBase kb) {
        SplitConfig splitConfig = parseSplitConfig(kb.getSplitConfig());
        return KnowledgeBaseResponse.builder()
                .id(kb.getId())
                .kbCode(kb.getKbCode())
                .name(kb.getName())
                .description(kb.getDescription())
                .embeddingModel(kb.getEmbeddingModel())
                .embeddingDimension(kb.getEmbeddingDimension())
                .chunkSize(splitConfig.getChunkSize())
                .chunkOverlap(splitConfig.getChunkOverlap())
                .status(kb.getStatus())
                .documentCount(kb.getDocumentCount())
                .chunkCount(kb.getChunkCount())
                .createdAt(kb.getCreatedAt())
                .updatedAt(kb.getUpdatedAt())
                .build();
    }

    private KnowledgeDocumentResponse toDocumentResponse(KnowledgeDocument document) {
        return KnowledgeDocumentResponse.builder()
                .id(document.getId())
                .kbId(document.getKbId())
                .fileName(document.getFileName())
                .fileType(document.getFileType())
                .fileSize(document.getFileSize())
                .vectorizeStatus(document.getVectorizeStatus())
                .chunkCount(document.getChunkCount())
                .errorMessage(document.getErrorMessage())
                .createdAt(document.getCreatedAt())
                .build();
    }

    private SplitConfig parseSplitConfig(String json) {
        try {
            if (!StringUtils.hasText(json)) {
                return new SplitConfig();
            }
            return objectMapper.readValue(json, SplitConfig.class);
        } catch (IOException ex) {
            return new SplitConfig();
        }
    }

    private String toSplitConfigJson(Integer chunkSize, Integer chunkOverlap) {
        SplitConfig config = new SplitConfig();
        if (chunkSize != null) {
            config.setChunkSize(chunkSize);
        }
        if (chunkOverlap != null) {
            config.setChunkOverlap(chunkOverlap);
        }
        try {
            return objectMapper.writeValueAsString(config);
        } catch (JsonProcessingException ex) {
            return "{\"chunkSize\":512,\"chunkOverlap\":64}";
        }
    }
}
