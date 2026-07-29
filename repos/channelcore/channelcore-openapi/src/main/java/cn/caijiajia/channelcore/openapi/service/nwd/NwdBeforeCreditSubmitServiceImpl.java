package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.BaseCreditSubmitServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 进件上传文件
 */
@Slf4j
@Service
public class NwdBeforeCreditSubmitServiceImpl extends BaseCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private NwdUserImageService nwdUserImageService;

    /**
     * 获取信用渠道名称
     *
     * 此方法用于返回系统中配置的信用渠道名称，该渠道名称是与系统常量NWD_ROUTENAME对应的
     * 通过覆盖此方法，可以确保在需要时正确返回渠道名称，从而避免硬编码和提高代码的可维护性
     *
     * @return 返回信用渠道名称，即NWD_ROUTENAME的值
     */
    @Override
    public String getCreditChannel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 在提交信用申请前执行的前置检查和处理流程。
     *
     * @param applyRequest 包含信用申请详细信息的请求对象，例如用户申请信用时提供的各种数据。
     * @return 前置检查是否通过的标志。当前实现中，只要流程执行不出现异常，总是返回true。
     * 如果检查失败（例如缺少必要的人脸照片或身份证照片），会抛出异常。
     */
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        nwdUserImageService.getUserImages(applyRequest, applyRequest.getApplyNo(),SystemConstant.NWD_ROUTENAME, applyRequest.getUid());
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

    /**
     * 在所有属性设置完成后执行的方法
     *
     * 此方法主要用于在属性设置完成后进行一些初始化或检查操作
     * 它是Spring框架的InitializingBean接口的一部分，允许对象在所有必需的属性被设置后执行初始化逻辑
     *
     * @throws Exception 如果初始化过程中发生错误，则抛出异常
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("{} beforeCreditSubmitServiceImpl start", SystemConstant.NWD_ROUTENAME);
    }

    @Override
    protected boolean isLoadImgBase64() {
        return false;
    }

    @Override
    protected ImageInfoReq idCardBackDownload(CreditApplyRequest applyRequest) {
        return null;
    }

    @Override
    protected ImageInfoReq idCardFrontDownload(CreditApplyRequest applyRequest) {
        return null;
    }

    @Override
    protected ImageInfoReq facePhotoDownload(CreditApplyRequest applyRequest) {
        return null;
    }
}

