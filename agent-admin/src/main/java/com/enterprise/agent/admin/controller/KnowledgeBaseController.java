package com.enterprise.agent.admin.controller;

import com.enterprise.agent.admin.dto.knowledge.ChunkPreviewResponse;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeBaseCreateRequest;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeBaseResponse;
import com.enterprise.agent.admin.dto.knowledge.KnowledgeDocumentResponse;
import com.enterprise.agent.admin.dto.knowledge.RetrievalTestRequest;
import com.enterprise.agent.admin.security.SecurityUserDetails;
import com.enterprise.agent.admin.service.KnowledgeBaseService;
import com.enterprise.agent.common.result.Result;
import com.enterprise.agent.rag.model.RetrievalResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 知识库管理接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Tag(name = "知识库管理", description = "知识库 CRUD、文档上传、切片预览、检索测试")
@RestController
@RequestMapping("/api/v1/knowledge-bases")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @Operation(summary = "创建知识库")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:create')")
    @PostMapping
    public Result<KnowledgeBaseResponse> create(@Valid @RequestBody KnowledgeBaseCreateRequest request,
                                                @AuthenticationPrincipal SecurityUserDetails user) {
        return Result.success(knowledgeBaseService.create(request, user.getUserId()));
    }

    @Operation(summary = "知识库列表")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:read')")
    @GetMapping
    public Result<List<KnowledgeBaseResponse>> list() {
        return Result.success(knowledgeBaseService.listAll());
    }

    @Operation(summary = "知识库详情")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:read')")
    @GetMapping("/{id}")
    public Result<KnowledgeBaseResponse> detail(@PathVariable Long id) {
        return Result.success(knowledgeBaseService.getById(id));
    }

    @Operation(summary = "上传文档并向量化")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:upload')")
    @PostMapping("/{id}/documents")
    public Result<KnowledgeDocumentResponse> upload(@PathVariable Long id,
                                                    @RequestParam("file") MultipartFile file,
                                                    @AuthenticationPrincipal SecurityUserDetails user) {
        return Result.success(knowledgeBaseService.uploadDocument(id, file, user.getUserId()));
    }

    @Operation(summary = "文档列表")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:read')")
    @GetMapping("/{id}/documents")
    public Result<List<KnowledgeDocumentResponse>> documents(@PathVariable Long id) {
        return Result.success(knowledgeBaseService.listDocuments(id));
    }

    @Operation(summary = "切片预览")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:read')")
    @GetMapping("/{id}/documents/{docId}/chunks")
    public Result<ChunkPreviewResponse> chunks(@PathVariable Long id, @PathVariable Long docId) {
        return Result.success(knowledgeBaseService.previewChunks(id, docId));
    }

    @Operation(summary = "检索测试")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('kb:read')")
    @PostMapping("/{id}/retrieve")
    public Result<RetrievalResult> retrieve(@PathVariable Long id,
                                            @Valid @RequestBody RetrievalTestRequest request) {
        return Result.success(knowledgeBaseService.testRetrieval(id, request));
    }
}
