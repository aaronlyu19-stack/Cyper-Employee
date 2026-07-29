package cn.caijiajia.channelcoreapi.integration.applycenter;

import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 进件申请外部接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
public interface IApplyCenterDelegator extends IDelegator {

    /**
     * 进件申请接口
     *
     * @param creditApplyBO 进件申请请求对象
     * @return CreditApplySubmitBO
     */
    CreditApplySubmitBO channelApply(CreditApplyBO creditApplyBO);

    /**
     * 贷中补件-补充身份信息
     *
     * @param lendSubmitBO lendSubmitBO
     */
    void supplementInfoV1(LendSubmitBO lendSubmitBO);

    /**
     * 贷中补件-补充lbsInfo,联系人信息等
     *
     * @param lendSubmitBO lendSubmitBO
     */
    void sceneSupplyment(LendSubmitBO lendSubmitBO);

    /**
     * 补件
     *
     * @param supplementInfoBo supplementInfoBo
     */
    void sceneSupplyment(CreditSupplementInfoBo supplementInfoBo);

    /**
     * 查询授信申请结果
     *
     * @param uid
     * @param lawId
     * @return
     */
    CreditApplyAuditBO getApplySubmitRecord(String uid, String lawId);

    /**
     * 同步授信申请结果
     *
     * @param creditApplyAuditBO 同步信息
     * @return 同步结果
     */
    CreditApplyAuditBO syncAuditResult(CreditApplyAuditBO creditApplyAuditBO);

    /**
     * 用户补充资料(授信补件场景)
     *
     * <p>用于处理授信补件流程中的用户影像资料上传和信息补充。
     * 默认实现为空,需要具体的渠道实现类根据业务需求进行覆盖。</p>
     *
     * <p>典型使用场景:</p>
     * <ul>
     *   <li>授信审核过程中需要用户补充身份证影像</li>
     *   <li>授信审核过程中需要用户补充人脸照片</li>
     *   <li>其他授信补件场景</li>
     * </ul>
     *
     * <p><b>注意事项</b>:</p>
     * <ul>
     *   <li>调用前需要确保creditApplyBO中包含完整的用户基本信息和身份证信息</li>
     *   <li>imageDataBO中应包含身份证正反面、人脸照片等影像资料</li>
     *   <li>supplier用于标识补件信息的来源渠道,便于追溯</li>
     * </ul>
     *
     * @param creditApplyBO 渠道申请信息,包含用户基本信息、身份证信息、联系人信息等,不能为null
     * @param imageDataBO   影像件信息,包含身份证正反面、人脸照片等,不能为null
     * @param supplier      供应商标识,用于标识补件信息的来源渠道,不能为空
     * @since 2025-12-09 (feature_6457: 梅州-影像件补件)
     */
    default void supplementInformation(CreditApplyBO creditApplyBO, ImageDataBO imageDataBO, String supplier) {
        // 默认空实现,子类可选择性覆盖
    }

    /**
     * 获取用户授信审核状态
     *
     * @param uid 用户uid
     * @return 用户授信审核状态
     */
    default AuditStatusBO auditStatus(String uid) {
        throw new UnsupportedOperationException();
    }
}
