package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CertValidLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CertValidLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.*;

@Slf4j
@Service
public class SrcbSupplementService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private CertValidLogService certValidLogService;
    @Autowired
    private Configs configs;

    public void execute(String params) {
        // s3FilePath:zrb/repay/suppleInfo.txt
        if (StringUtils.isBlank(params)) {
            Map<String, String> supplementMap = configs.getFundSupplementInfo().get(BankEnum.SRCBANK.name());
            BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
            Date date = DateUtils.stringToDate(supplementMap.get("startTime"), DateStyle.YYYY_MM_DD_HH_MM_SS);
            bfFlowInfoExample.createCriteria().andBizKeyEqualTo("fundcore_srcbank_patch_bolt").andCreatedAtGreaterThan(date);
            int smCount = bfFlowInfoMapper.countByExample(bfFlowInfoExample);
            if (smCount > Integer.valueOf(supplementMap.get("maxCount"))) {
                log.info("上海农商补件已完成，补件数：{}", smCount);
                return;
            }
            String s3FilePath=supplementMap.get("s3FilePath");
            log.info("补件数据s3路径：{}", s3FilePath);
            String fileStr = downFilefromS3(s3FilePath);
//            log.info("补件数据文件内容：{}", fileStr);

            int end = smCount + 30;
            int start = smCount > 0 ? smCount : 0;

            log.info("上海农商补件开始：{}", start);
            try (Scanner scanner = new Scanner(fileStr)) {
                int i = 1;
                while (scanner.hasNextLine()) {
                    String serialNo = scanner.nextLine();
                    if (i > start && i <= end) {
                        executeSupple(serialNo);
                    }
                    i++;
                }
            } catch (Exception e) {
                log.warn("上海农商补件文件解析失败", e);
                throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
            }
        } else {
            log.info("srcbSupplementJob request params:{}", params);
            if (params.contains(".txt")) {
                String fileStr = downFilefromS3(params);
//                log.info("{}补件数据文件内容：{}", params, fileStr);
                try (Scanner scanner = new Scanner(fileStr)) {
                    List<JSONObject> list = new ArrayList<>();
                    while (scanner.hasNextLine()) {
                        String serialNo = scanner.nextLine();
                        executeSupple(serialNo);//getCreditInfoByRsv1
                    }
                } catch (Exception e) {
                    log.warn("上海农商补件文件解析失败", e);
                    throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
                }
            } else {
                if (params.contains(",")) {
                    String[] serialNos = params.split(",");
                    for (String serialNo : serialNos) {
                        executeSupple(serialNo);
                    }
                } else {
                    executeSupple(params);
                }

            }
        }
    }

    private void executeSupple(String serialNo) {
        CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(serialNo);
        if (creditInfo == null) {
            log.info("上海农商补件文件授信数据未查到{}", serialNo);
            return;
        }
        List<StageOrder> stageOrderList = stageOrderService.queryStageOrderByUid(creditInfo.getUid());
        StageOrder stageOrder = CollectionUtils.isEmpty(stageOrderList) ? null : stageOrderList.get(0);
        if (stageOrder == null) {
            log.info("上海农商补件用户订单未查到{}", creditInfo.getUid());
            return;
        }

        CertValidLog certValidLog = certValidLogService.selectCertValidLogByUid(stageOrder.getUid());
        if (certValidLog != null && certValidLog.getResult().equals(StatusEnum.SUCCESS.toString())) {
            log.info("上海农商补件历史已补件成功{}", serialNo);
            return;
        }
        String bizSerial = UUID.randomUUID().toString();
        LendForm lendForm = new LendForm();
        lendForm.setUid(stageOrder.getUid());
        lendForm.setBank(BankEnum.SRCBANK.toString());
        lendForm.setDebitCardNo(stageOrder.getLendCardNo());
        lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
        lendForm.setAmount(stageOrder.getAmount());
        lendForm.setBizSerial(bizSerial);
        lendForm.setAssetId(stageOrder.getAssetId());

        JSONObject dataJson = new JSONObject();
        dataJson.put("suppleType", "job");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bank(BankEnum.SRCBANK.toString())
                .bizSupport(BizSupportEnum.CREDIT)
                .lendProcess(LendProcessParam.builder()
                        .stageOrder(stageOrder.getStageOrderNo())
                        .amount(stageOrder.getAmount())
                        .build())
                .lendForm(lendForm)
                .dataJson(dataJson)
                .build();
        log.info("开始创建补件业务流：{}",bizSerial);
        bizFlowFactory.createBizFlow("fundcore_srcbank_patch_bolt", bizSerial, Maps.newHashMap(), lendTransBo);
    }

    protected String downFilefromS3(String fileName) {
        return s3FileTransferService.downloadString(fileName, getChartName());
    }

    protected String getChartName() {
        return Charset.defaultCharset().name();
    }
}
