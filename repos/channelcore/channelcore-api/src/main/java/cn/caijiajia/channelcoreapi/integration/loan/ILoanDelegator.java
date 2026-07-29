package cn.caijiajia.channelcoreapi.integration.loan;

import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;

import java.util.List;

/**
 * 调用Loan应用相关接口委托类
 *
 * @author wuqingwu
 * @create 2025/02/12 19:18
 */
public interface ILoanDelegator extends IDelegator {

    /**
     * 订单查询
     *
     * @param uid         用户id
     * @param orderNoList 订单号
     * @param statusList  订单状态
     * @param includePlan 是否包含分期
     * @return List<StageOrderBO>
     */
    List<StageOrderBO> getOrdersInfo(String uid, List<String> orderNoList, List<String> statusList, Boolean includePlan);
    
    /**
     * 通知zhxloancore 入账
     *
     * @param batchNo         批次号
     * @param bucketName      桶名称
     * @param source          渠道来源
     * @param fileIncomeItems 文件对象列表
     * @return true-通知成功, false-通知失败
     */
    boolean fileIncomeNotice(String batchNo, String bucketName, String source, List<FileIncomeItem> fileIncomeItems);

    /**
     * 凭证同步到 loancore
     * <p>
     * 将放款凭证或代偿凭证同步到 loancore 系统,用于订单凭证管理。
     * 支持的凭证类型:
     * <ul>
     *   <li>LOAN - 放款凭证</li>
     *   <li>COMPENSATION - 代偿凭证</li>
     * </ul>
     * </p>
     *
     * @param certificateSyncList 凭证同步业务对象,包含凭证类型、订单号、凭证文件等信息
     * @return true-同步成功, false-同步失败
     */
    boolean certificateSync(List<CertificateSyncBO> certificateSyncList);
}
