package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.bqdbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.enums.ReconTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.SampleUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 青岛银行新系统放款对账分析类
 *
 * @author wangyue
 */
@Slf4j
@Service("bqdbankLoanAnalysisService")
public class BqdBankLoanAnalysisServiceImpl implements IAnalysisService {

    private static final BigDecimal HUNDRED = new BigDecimal(100);

    /**
     * 青岛银行放款对账文件字段说明：
     * 0    PartnerPutoutNo     放款业务编号
     * 1    PartnerCode         合作方编号          合作机构代码
     * 2    ProductId           产品编号
     * 3    PartnerApplyNo      合作方业务编号
     * 4    ApplySerialNo       申请流水号
     * 5    TranStatus          交易状态            AA-成功AB-失败
     * 6    CancelFlag          取消标识
     * 7    TransDate           交易日期            YYYYMMDD
     * 8    TransTime           交易时间
     * 9    AcctNo              贷款账户
     * 10   BusinessSum         金额               (15,2)
     * 11   OrgType             第三方合作贷款类型
     * 12   ErrCodE             错误代码
     * 13   ErrMsg              错误描述
     * 14   Rate                利率
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("青岛银行新系统放款对账文件解析BqdBankLoanAnalysisServiceImpl#parseFile的入参fileStr=[{}] type=[{}]", fileStr, type);
        ArrayList<JSONObject> jsonObjects = Lists.newArrayList();
        try (Scanner scanner = new Scanner(fileStr)) {
            //如果有一行
            while (scanner.hasNextLine()) {
                //如果有一行
                String line = scanner.nextLine();
                if (StringUtils.isBlank(line)) {
                    continue;
                }
                try {
                    List<String> format = Lists.newArrayList(Splitter.on("|").split(line));
                    // 业务流水号 用来从stageOrder表捞订单使用
                    String bizSerial = format.get(0);
                    // 放款金额
                    BigDecimal transAmt = new BigDecimal(format.get(10)).multiply(HUNDRED);
                    // 交易日期 yyyyMMdd
                    String transDt = format.get(7);
                    RepayReconInfo reconInfo = RepayReconInfo.builder()
                            .transId(bizSerial).reconType(ReconTypeEnum.LOAN.name()).transDate(transDt)
                            .transAmt(transAmt).transStatus("AA".equals(format.get(5)) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED).originData(line).build();
                    jsonObjects.add(JSON.parseObject(JSON.toJSONString(reconInfo)));
                } catch (Exception e) {
                    log.warn("解析青岛银行新系统的放款对账文件发生异常  出现异常的行内容line=[{}]", line, e);
                    throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析青岛银行新系统的放款对账文件发生异常  出现异常的行内容line=[%s]", line));
                }
            }
        } catch (Exception ex) {
            log.warn("读取青岛银行新系统的放款对账文件发生异常", ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "解析青岛银行新系统的放款对账文件发生异常");
        }
        log.info("青岛银行新系统放款对账文件解析BqdBankLoanAnalysisServiceImpl#parseFile的出参jsonObjects=[{}]", jsonObjects);
        executeSample(jsonObjects, fileStr, type, 50);
        return jsonObjects;
    }

    /**
     * 抽样对比脚本前后的放款对账文件解析后的数据是否一致，稳定后删除这块代码
     */
    private void executeSample(List<JSONObject> originList, String fileStr, String type, Integer printNum) {
        try {
            IAnalysisService service = SpringApplicationContextManager.getGroovyTargetService(IAnalysisService.class, BankEnum.BQDBANK, type);
            if (service == null) {
                log.warn("做放款对账文件解析的抽样对比时没有找到合适的IAnalysisService");
                return;
            }
            List<JSONObject> targetList = service.parseFile(fileStr, type);
            if (originList.size() < printNum || targetList.size() < printNum) {
                log.info("BqdBankLoanAnalysisServiceImpl.executeSample.originList=[{}]", JSON.toJSONString(originList));
                log.info("BqdBankLoanAnalysisServiceImpl.executeSample.targetList=[{}]", JSON.toJSONString(targetList));
                return;
            }

            //固定抽样40条
            int sampleTotal = 40;
            int max = Math.min(originList.size(), targetList.size());
            List<Integer> sampleIndexList = SampleUtils.getRandomId(0, max, sampleTotal);
            for (Integer index : sampleIndexList) {
                log.info("BqdBankLoanAnalysisServiceImpl.executeSample.originList[{}]=[{}]", index, JSON.toJSONString(originList.get(index)));
                log.info("BqdBankLoanAnalysisServiceImpl.executeSample.targetList[{}]=[{}]", index, JSON.toJSONString(targetList.get(index)));
            }
        }catch (Exception ex){
            log.warn("BqdBankLoanAnalysisServiceImpl执行抽样发生异常executeSample", ex);
        }
    }

}
