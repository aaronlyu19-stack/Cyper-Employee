package cn.caijiajia.channelcoreapi.processor.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertTransTypeEnum;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.settlecert.SettleCertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 结清证明文件传输
 *
 * @author liuchenglong
 * @date 2025/09/06/17:00
 */
@Service
public class SettleCertTransferProcess extends BaseSettleCertProcess {


    @Autowired
    private SettleCertService settleCertService;

    @Override
    public ProcessResult process(ProcessContext<SettleCertContext> processContext, SettleCertContext settleCertContext) {
        loadIfAbsent(settleCertContext);
        SettleCertApplyBO settleCertApplyBO = settleCertContext.getSettleCertApplyBO();

        // 结清证明文件传输
        settleCertTransfer(settleCertApplyBO);

        // 设置结清证明申请状态为-已开具
        settleCertApplyBO.setSettleCertStatus(SettleCertStatusEnum.ISSUED);
        settleCertApplyBO.setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());

        // 更新结清证明申请纪录
        updateSettleCertRecord(settleCertApplyBO);

        return createSuccessProcessResult();
    }

    private void settleCertTransfer(SettleCertApplyBO settleCertApplyBO) {
        SettleCertExtendInfoBO extendInfo = Optional.ofNullable(settleCertApplyBO.getExtendInfo()).orElse(new SettleCertExtendInfoBO());
        settleCertApplyBO.setExtendInfo(extendInfo);

        SettleCertTransTypeEnum transType = extendInfo.getTransType();
        // 文件传输方式为空，默认不需要传输，直接返回成功
        if (transType == null) {
            return;
        }
        if (SettleCertTransTypeEnum.SFTP.equals(transType)) {
            // SFTP传输文件，并获取上传的目标路径
            String uploadPath = settleCertService.transferBySftp(settleCertApplyBO);
            extendInfo.setUploadChannelPath(uploadPath);
            return;
        }
        throw new ApiBizException(ResponseEnum.SETTLE_CERT_TRANSFER_ERROR, "不支持的结清证明传输类型");
    }


    @Override
    public String getName() {
        return "结清证明文件传输";
    }
}
