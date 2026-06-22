package com.enterprise.agent.rag.model;

import lombok.Data;

/**
 * 文档切分配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class SplitConfig {

    /** 切片大小（字符数） */
    private int chunkSize = 512;

    /** 切片重叠（字符数） */
    private int chunkOverlap = 64;
}
