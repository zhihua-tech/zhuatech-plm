/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.common;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.web.bind.annotation.*;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
@RestControllerAdvice public class GlobalExceptionHandler {
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @ExceptionHandler(BusinessException.class) ResponseEntity<ApiResponse<Void>> business(BusinessException e){return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e){var error=e.getBindingResult().getFieldError();return ResponseEntity.badRequest().body(ApiResponse.fail(error==null?"请求参数不正确":error.getDefaultMessage()));}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @ExceptionHandler({ReviewConflict.class,org.springframework.dao.OptimisticLockingFailureException.class})
    public ResponseEntity<ApiResponse<Void>> stale(){
        return ResponseEntity.status(409).body(ApiResponse.fail("该变更已被其他人处理，请刷新后查看最新记录"));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> roleBlocked(){
        return ResponseEntity.status(403).body(ApiResponse.fail("无权处理该变更，请核对阶段和经办人"));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> blank(){
        return ResponseEntity.badRequest().body(ApiResponse.fail("请提交完整操作、版本与处理意见"));
    }
}
