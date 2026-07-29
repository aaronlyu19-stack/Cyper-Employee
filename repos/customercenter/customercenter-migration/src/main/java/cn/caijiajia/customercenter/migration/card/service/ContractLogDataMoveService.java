package cn.caijiajia.customercenter.migration.card.service;

import cn.caijiajia.customercenter.card.po.CardSignContractLog;
import cn.caijiajia.customercenter.card.repository.CardSignContractLogRepo;
import cn.caijiajia.customercenter.migration.card.po.ContractLog;
import cn.caijiajia.customercenter.migration.card.po.OriginalCard;
import cn.caijiajia.customercenter.migration.card.repository.ContractLogRepo;
import cn.caijiajia.customercenter.migration.card.repository.OriginalCardRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 协议数据迁移 来源数据：card.card_sign_contract_log
 *
 * @author 黄昊
 * @date 2024/6/25 6:06 PM
 */
@Service
@Slf4j
public class ContractLogDataMoveService implements IDataSynHandle<ContractLog> {

    private static final String SUCCESS = "SUCCESS";

    @Resource
    private ContractLogRepo contractLogRepo;

    @Resource
    private CardSignContractLogRepo cardSignContractLogRepo;

    @Resource
    private OriginalCardRepo originalCardRepo;

    @Override
    public List<ContractLog> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        return contractLogRepo.findMoveData(minId, maxId);
    }

    @Override
    public List<ContractLog> fetchDataByPk(IncrementDataSynTask task) {
        ContractLog contractLog = contractLogRepo.findByPrimaryKey(Integer.valueOf(task.getDataPk()));
        return Objects.nonNull(contractLog) ? Lists.newArrayList(contractLog) : new ArrayList<>();
    }

    @Override
    public boolean synData(ContractLog data) throws SkipSynException {
        boolean skipCompare = !SUCCESS.equals(data.getState()) || (StringUtils.isBlank(data.getUid()) && (data.getContractSerial().startsWith("BT") || data.getContractSerial().startsWith("CH") || data.getContractSerial().startsWith("HE") || data.getContractSerial().startsWith("BL")));
        if (skipCompare) {
            log.info("非成功状态|无uid的协议签约记录，无需比对:{}", JSON.toJSONString(data));
            return true;
        }
        String cardNo = "";
        String cardId = "";
        String contractSerial = data.getContractSerial();
        if (StringUtils.isNotBlank(contractSerial)) {
            cardNo = data.getContractSerial().substring(0, contractSerial.indexOf("_"));
            // 根据卡号+uid查询cardId
            OriginalCard originalCard = originalCardRepo.findCard(cardNo, data.getUid());
            if (Objects.nonNull(originalCard)) {
                cardId = originalCard.getCardId();
            }
        }
        CardSignContractLog cardSignContractLog = new CardSignContractLog();
        cardSignContractLog.setUid(data.getUid());
        cardSignContractLog.setCardId(cardId);
        cardSignContractLog.setCardNo(cardNo);
        cardSignContractLog.setContractName(data.getContractName());
        cardSignContractLog.setContractSerial(contractSerial);
        // 历史迁移，都是true
        cardSignContractLog.setValid(true);
        cardSignContractLog.setCreatedAt(data.getCreatedAt());
        cardSignContractLog.setUpdatedAt(data.getUpdatedAt());
        cardSignContractLogRepo.save(cardSignContractLog);
        return true;
    }

    @Override
    public boolean compareData(ContractLog data, String pkType, Object pk) {
        if(Objects.isNull(data)){
            throw SkipSynException.of("查询原数据为空,跳过比对");
        }
        // 如果不是成功的，则跳过
        boolean skipCompare = !SUCCESS.equals(data.getState()) || (StringUtils.isBlank(data.getUid()) && (data.getContractSerial().startsWith("BT") || data.getContractSerial().startsWith("CH") || data.getContractSerial().startsWith("HE") || data.getContractSerial().startsWith("BL")));
        if (skipCompare) {
            log.info("非成功状态|无uid的协议签约记录，无需比对:{}", JSON.toJSONString(data));
            return true;
        }
        // 根据contract_serial+contract_name 查询协议记录在客户中心表中是否存在
        List<CardSignContractLog> cardSignContractLogs = cardSignContractLogRepo.findCardSignContractLogs(data.getContractSerial(), data.getContractName());
        numberCompare(cardSignContractLogs, "cardSignContractLog:");

        CardSignContractLog cardSignContractLog = cardSignContractLogs.get(0);
        // 比较uid
        compare(data.getUid(), cardSignContractLog.getUid(), "uid比对不一致");

        // cardId与cardNo为原有表数据中没有的，无需比对
        String cardNo = data.getContractSerial().substring(0, data.getContractSerial().indexOf("_"));
        compare(cardNo, cardSignContractLog.getCardNo(), "cardNo比对不一致");
        return true;
    }

    @Override
    public boolean synIncrementData(ContractLog data, String operationType) {

        // 根据协议流水号查询协议是否存在,如果已存在，则不用处理了
        CardSignContractLog cardSignContractLog = cardSignContractLogRepo.findCardSignContractLog(data.getContractSerial(), data.getContractName());
        if (Objects.isNull(cardSignContractLog)) {
            // 判断当前状态是否是成功，如果是成功，则处理，不成功，则暂不处理，等后续成功的更新会进行处理
            if ("SUCCESS".equals(data.getState())) {
                this.synData(data);
            } else {
                throw SkipSynException.of("当前签约记录非成功，暂不处理");
            }
        } else {
            throw SkipSynException.of("该协议签约记录已存在，无需处理");
        }
        return true;
    }
    @Override
    public boolean dataRepair(ContractLog data, String dataPkType, String dataPk,String errMsg) {

        // 走增量同步数据重新同步一次
        synIncrementData(data, null);

        // 同步完成，重新对数
        compareData(data, null, null);

        return true;
    }

}
