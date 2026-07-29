package cn.caijiajia.channelcoreapi.integration.loan.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.LoanMapping;
import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq.CertificateSyncTaskItem;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;
import cn.caijiajia.loancore.common.resp.CertificateSyncResp;
import cn.caijiajia.loancore.common.resp.FileIncomeNoticeResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.FileIncomeClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 调用 zhxloancore 应用相关接口委托实现类
 * <p>
 * 负责与 zhxloancore 系统交互,支持以下功能:
 * <ul>
 *   <li>订单信息查询</li>
 *   <li>文件入账通知</li>
 *   <li>凭证同步</li>
 * </ul>
 * </p>
 *
 * @author shaowei.duan
 * @date 2025-06-17
 */
@Component
public class ZhxLoanDelegator extends BaseZhxDelegator implements ILoanDelegator {

    @Autowired
    private FileIncomeClient fileIncomeClient;

    @Autowired
    private LoanClient loanClient;

    @Override
    protected String callError() {
        return CallError.CALL_LEND_ERROR.getMsg();
    }

    /**
     * 查询订单信息
     * <p>
     * <b>注意:</b> 该方法暂未实现,返回 null
     * </p>
     *
     * @param uid         用户ID
     * @param orderNoList 订单号列表
     * @param statusList  订单状态列表
     * @param includePlan 是否包含分期计划
     * @return 订单信息列表,当前返回 null
     */
    @Override
    public List<StageOrderBO> getOrdersInfo(String uid, List<String> orderNoList, List<String> statusList,
                                            Boolean includePlan) {
        // TODO: 实现订单查询逻辑
        return null;
    }

    /**
     * 通知 zhxloancore 文件入账
     * <p>
     * 将回灌文件信息通知到 zhxloancore 系统进行入账处理
     * </p>
     *
     * @param batchNo         批次号
     * @param bucketName      桶名称
     * @param source          渠道来源
     * @param fileIncomeItems 文件入账项列表
     * @return true-通知成功, false-通知失败
     */
    @Override
    public boolean fileIncomeNotice(String batchNo, String bucketName, String source,
                                     List<FileIncomeItem> fileIncomeItems) {
        FileIncomeNoticeResp resp = super.apply(() -> {
            try {
                return fileIncomeClient.fileIncomeNotice(
                        new FileIncomeNoticeReq()
                                .setBatchNo(batchNo)
                                .setBucketName(bucketName)
                                .setSource(source)
                                .setFileIncomeItems(fileIncomeItems));
            } catch (Exception e) {
                log.error("通知 zhxloancore 回灌文件入账操作失败 - 批次号:{}, 桶名:{}, 来源:{}",
                         batchNo, bucketName, source, e);
                throw e;
            }
        });

        String respCode = Optional.ofNullable(resp)
                .map(FileIncomeNoticeResp::getRespCode)
                .orElse(null);

        return String.valueOf(ErrorResponseEnum.SUCCESS.getCode()).equals(respCode);
    }

    /**
     * 凭证同步到 loancore
     * <p>
     * 批量创建凭证同步任务,将放款凭证或代偿凭证同步到 loancore 系统
     * </p>
     *
     * @param certificateSyncList 凭证同步业务对象列表
     * @return true-同步成功, false-同步失败
     */
    @Override
    public boolean certificateSync(List<CertificateSyncBO> certificateSyncList) {
        return super.apply(() -> {
            // 转换为凭证同步任务项
            final List<CertificateSyncTaskItem> certificateSyncTaskItems =
                    LoanMapping.INSTANCE.convertCertificateSyncBOList(certificateSyncList);

            // 创建凭证同步任务
            final CertificateSyncResp certificateSyncResp =
                    loanClient.createCertificateSyncTask(
                            new CertificateSyncTaskCreateReq().setTasks(certificateSyncTaskItems));

            // 非空校验
            if (certificateSyncResp == null) {
                log.warn("凭证同步失败 - loancore 返回结果为空");
                return false;
            }

            // 判断是否成功
            return String.valueOf(ErrorResponseEnum.SUCCESS.getCode()).equals(certificateSyncResp.getRespCode());
        });
    }
}
