package com.zzyl.nursing.domain;

import com.zzyl.common.annotation.Excel;
import com.zzyl.common.core.domain.BaseEntity;
import lombok.Data;  import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * 护理计划和项目关联对象 nursing_project_plan
 * 
 * @author daiyan
 * @date 2026-12-23
 */
    @Data      @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "护理计划和项目关联对象", name = "NursingProjectPlan")
public class NursingProjectPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @Schema(description = "${column.columnComment}")
    private Long id;

    /** 计划id */
    @Excel(name = "计划id")
    @Schema(description = "计划id")
    private Long planId;

    /** 项目id */
    @Excel(name = "项目id")
    @Schema(description = "项目id")
    private Long projectId;

    /** 计划执行时间 */
    @Excel(name = "计划执行时间")
    @Schema(description = "计划执行时间")
    private String executeTime;

    /** 执行周期 0 天 1 周 2月 */
    @Excel(name = "执行周期 0 天 1 周 2月")
    @Schema(description = "执行周期 0 天 1 周 2月")
    private Integer executeCycle;

    /** 执行频次 */
    @Excel(name = "执行频次")
    @Schema(description = "执行频次")
    private Integer executeFrequency;


}
