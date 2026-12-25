/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.controller;

import cn.zhuatech.plm.common.ApiResponse;
import cn.zhuatech.plm.dto.PlmDto.*;
import cn.zhuatech.plm.service.ChangeGate;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@RestController
@RequestMapping("/api/plm/changes")
public class ChangeGateController {
    private final ChangeGate gate;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ChangeGateController(ChangeGate gate){this.gate=gate;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PRODUCT_ENGINEER')")
    public ApiResponse<ChangeView> create(@Valid @RequestBody CreateChangeRequest request) {
        return ApiResponse.ok("工程变更已保存",gate.create(request));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping("/{id}")
    public ApiResponse<ChangeGate.Form> read(@PathVariable Long id) {
        return ApiResponse.ok(gate.form(id));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PRODUCT_ENGINEER')")
    public ApiResponse<ChangeView> correct(@PathVariable Long id,@RequestParam long expectedRevision,
                                           @Valid @RequestBody CreateChangeRequest input) {
        return ApiResponse.ok(gate.editDraft(id,expectedRevision,input));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PatchMapping("/{id}/advance")
    public ApiResponse<ChangeView> apply(@PathVariable Long id,
            @Valid @RequestBody ChangeGate.ReviewAction action){
        return ApiResponse.ok("处理成功",gate.transition(id,action));
    }
}
