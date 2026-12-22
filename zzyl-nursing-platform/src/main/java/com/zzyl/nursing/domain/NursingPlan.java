package com.zzyl.nursing.domain;

import com.zzyl.common.annotation.Excel;
import com.zzyl.common.core.domain.BaseEntity;
import lombok.Data;  import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * 护理计划对象 nursing_plan
 * 
 * @author daiyan
 * @date 2026-12-22
 */
    @Data      @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "护理计划对象", name = "NursingPlan")
public class NursingPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @Schema(description = "编号")
    private Long id;

    /** 排序号 */
    @Excel(name = "排序号")
    @Schema(description = "排序号")
    private Integer sortNo;

    /** 名称 */
    @Excel(name = "名称")
    @Schema(description = "名称")
    private String planName;

    /** 状态 0禁用 1启用 */
    @Excel(name = "状态 0禁用 1启用")
    @Schema(description = "状态 0禁用 1启用")
    private Integer status;


}
