package com.enterprise.agent.common.result;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通用分页查询参数。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Min(value = 1, message = "页码最小为 1")
    private long page = 1;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 200, message = "每页条数最大为 200")
    private long size = 20;

    /** 排序字段 */
    private String sortBy;

    /** 是否升序 */
    private boolean asc = false;
}
