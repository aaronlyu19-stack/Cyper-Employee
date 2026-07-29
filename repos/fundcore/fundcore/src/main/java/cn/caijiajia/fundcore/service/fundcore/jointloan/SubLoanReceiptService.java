package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.domain.SubLoanReceiptExample;
import cn.caijiajia.fundcore.mapper.SubLoanReceiptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 子借据服务类，提供子借据的批量插入和查询功能。
 *
 * @author 黄士民
 * @date 2025/5/21 10:37
 */
@Service
public class SubLoanReceiptService {

    @Autowired
    private SubLoanReceiptMapper subLoanReceiptMapper;

    /**
     * 批量插入子借据记录。
     * 遍历子借据列表，使用映射器的选择性插入方法将每条子借据记录插入数据库。
     *
     * @param subLoanReceiptList 子借据对象列表
     */
    public void batchInsert(List<SubLoanReceipt> subLoanReceiptList) {
        // 遍历子借据列表，调用映射器的选择性插入方法
        subLoanReceiptList.forEach(subLoanReceiptMapper::insertSelective);
    }

    /**
     * 根据用户 ID、子资金方和合作状态列表查询成功的子借据记录。
     *
     * @param uid      用户 ID
     * @param subFund  子资金方
     * @param hbStatus 合作状态列表
     * @return 符合条件的子借据对象列表
     */
    public List<SubLoanReceipt> querySuccessLoanReceiptByUidAndSubFund(String uid, String subFund, List<String> hbStatus) {
        // 创建子借据查询条件对象
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        // 设置查询条件：子资金方等于传入的子资金方，合作状态在传入的状态列表中，用户 ID 等于传入的用户 ID
        subLoanReceiptExample.createCriteria().andSubFundEqualTo(subFund).andHbStatusIn(hbStatus)
                .andUidEqualTo(uid);
        // 执行查询并返回符合条件的子借据列表
        return subLoanReceiptMapper.selectByExample(subLoanReceiptExample);
    }

    /**
     * 根据主资方 + 订单号，更新订单状态为结清
     *
     * @param uploadSubLoanReceipt
     * @param fund
     * @param stageOrderNo
     */
    public void updateSubLoanReceipt2PayOff(SubLoanReceipt uploadSubLoanReceipt, String fund, String stageOrderNo) {
        // 创建子借据查询条件对象
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        // 设置查询条件：子资金方等于传入的子资金方，合作状态在传入的状态列表中，用户 ID 等于传入的用户 ID
        subLoanReceiptExample.createCriteria().andFundEqualTo(fund).andStageOrderNoEqualTo(stageOrderNo);
        // 执行查询并返回符合条件的子借据列表
        subLoanReceiptMapper.updateByExampleSelective(uploadSubLoanReceipt, subLoanReceiptExample);
    }

    /**
     * 更新子借据对资状态
     *
     * @param uploadSubLoanReceipt 子借据
     * @param subFund              子资方
     * @param stageOrderNo         订单号
     */
    public void updateSubLoanReceipt2PayOffBySubFund(SubLoanReceipt uploadSubLoanReceipt, String subFund, String stageOrderNo) {
        // 创建子借据查询条件对象
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        // 设置查询条件：子资金方 + 订单号
        subLoanReceiptExample.createCriteria().andSubFundEqualTo(subFund).andStageOrderNoEqualTo(stageOrderNo);
        // 执行查询并返回符合条件的子借据列表
        subLoanReceiptMapper.updateByExampleSelective(uploadSubLoanReceipt, subLoanReceiptExample);
    }

    /**
     * 根据子资方 和 子借据号查询子借据
     *
     * @param subAssetId 子资金包
     * @param receiptNo  子借据号
     * @return SubLoanReceipt
     */
    public SubLoanReceipt querySubLoanReceiptByReceiptNo(String subAssetId, String receiptNo) {
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        subLoanReceiptExample.createCriteria()
                .andSubLoanReceiptNoEqualTo(receiptNo)
                .andSubAssetIdEqualTo(subAssetId);
        List<SubLoanReceipt> subLoanReceipts = subLoanReceiptMapper.selectByExample(subLoanReceiptExample);
        if (subLoanReceipts.isEmpty()) {
            return null;
        }
        return subLoanReceipts.get(0);
    }

    public SubLoanReceipt querySubLoanReceiptByReceiptNo(String receiptNo) {
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        subLoanReceiptExample.createCriteria()
                .andSubLoanReceiptNoEqualTo(receiptNo);
        List<SubLoanReceipt> subLoanReceipts = subLoanReceiptMapper.selectByExample(subLoanReceiptExample);
        if (subLoanReceipts.isEmpty()) {
            return null;
        }
        return subLoanReceipts.get(0);
    }

    public List<SubLoanReceipt> querySubLoanReceiptByOrderId(Integer orderId) {
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        subLoanReceiptExample.createCriteria().andOrderIdEqualTo(Long.valueOf(orderId));
        // 执行查询并返回符合条件的子借据列表
        return subLoanReceiptMapper.selectByExample(subLoanReceiptExample);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateLendReconResult(String subLoanReceiptNo, String subAssetId, ReconResultStatus resultStatus) {
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        subLoanReceiptExample.createCriteria()
                .andSubLoanReceiptNoEqualTo(subLoanReceiptNo)
                .andSubAssetIdEqualTo(subAssetId);

        SubLoanReceipt subLoanReceipt = new SubLoanReceipt();
        subLoanReceipt.setReconStatus(resultStatus.name());
        subLoanReceiptMapper.updateByExampleSelective(subLoanReceipt, subLoanReceiptExample);
    }

    /**
     * 根据 stageOrderNo 和 bank 查询子借据
     *
     * @param stageOrderNo 订单号
     * @param bank         资方
     * @return 子借据列表
     */
    public List<SubLoanReceipt> querySubLoanReceiptByOrderNoAndBank(String stageOrderNo, String bank) {
        // 创建子借据查询条件对象
        SubLoanReceiptExample subLoanReceiptExample = new SubLoanReceiptExample();
        // 设置查询条件：子资金方 + 订单号
        subLoanReceiptExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(bank);
        return subLoanReceiptMapper.selectByExample(subLoanReceiptExample);
    }
}