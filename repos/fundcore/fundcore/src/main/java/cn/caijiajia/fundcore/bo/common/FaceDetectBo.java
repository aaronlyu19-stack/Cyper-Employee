package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import lombok.*;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2020/8/19 2:37 下午
 **/
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FaceDetectBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * uid
     */
    private String uid;

    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 人脸验证请求参数
     */
    private NeedFaceDetectReq faceDetectReq;

    /**
     * 人脸验证返回结果
     */
    private NeedFaceDetectResp faceDetectResp;
}
