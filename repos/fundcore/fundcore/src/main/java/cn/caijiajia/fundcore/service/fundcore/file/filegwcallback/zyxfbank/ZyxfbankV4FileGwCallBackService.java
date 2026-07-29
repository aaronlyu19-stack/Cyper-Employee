package cn.caijiajia.fundcore.service.fundcore.file.filegwcallback.zyxfbank;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.FoundConfigGwCallBackService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ZyxfbankV4FileGwCallBackService extends FoundConfigGwCallBackService {

    private static final String D_CONTRACT_FILE = "d.zyxfbankv4.contract.01";

    private static final String D_LPR_FILE = "d.zyxfbankv4.lpr.file";

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private BizFlowFactory bizFlowFactory;
    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        log.info("文件网关回灌处理：{}", fileGwNotifyReq.getInterfaceId());

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            String interfaceId = fileGwNotifyReq.getInterfaceId();
            String resultPath = fileGwNotifyReq.getResultPath();
            switch (interfaceId) {
                case D_CONTRACT_FILE:
                    handleContractFile(fileGwNotifyReq);
                    break;
                case D_LPR_FILE:
                    handleLprFile(commonService.findFileStr(resultPath));
                    break;
                default:
            }
        } catch (Exception e) {
            log.warn("中原分润文件解析失败", e);
            return RespCode.EXCEPT;
        }
        return RespCode.SUCCESS;
    }

    private void handleContractFile(FileGwNotifyReq fileGwNotifyReq) {
        genAndTransfer(getBank(), FileGenTypeEnum.CALLBACKCONTRACTRECHARGE, fileGwNotifyReq);
    }


    /**
     * 处理LPR文件
     *
     * @param fileStr
     */
    private void handleLprFile(String fileStr) {
        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        log.info("中原分润获取LPR利率，文件:{}", fileStr);
        LprQueryResult lprQueryResult = new LprQueryResult();
        try (Scanner scanner = new Scanner(fileStr)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (!Strings.isNullOrEmpty(file)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    JSONObject fileInfo = JSONObject.parseObject(file);
                    if ("01".equals(fileInfo.getString("lpr_rate_type"))) {
                        lprQueryResult.setBaseRate(fileInfo.getString("lpr_issue_maprice"));
                        lprQueryResult.setPublishDate(fileInfo.getString("lpr_maprice_issue_dt"));
                    }
                }
            }
            // 更新redis中lpr信息
            String lprKey = String.join(":", "fundcore", "lprInfo", getBank());
            redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), 365, TimeUnit.DAYS);
            log.info("中原分润LPR利率，在redis中的值:{}", redisClient.get(lprKey));
        } catch (Exception e) {
            log.warn("lpr文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    public void genAndTransfer(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        try {
            Date execDt = new Date();
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);
            Map<String, Object> extField = fileGwNotifyReq.getExtField();
            if (extField != null) {
                extField.put("bank", getBank());
            } else {
                extField = new HashMap<>();
                extField.put("bank", getBank());
                fileGwNotifyReq.setExtField(extField);
            }
            // 创建文件生成决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, fileGwNotifyReq);
            // 批量插入事务流（同事务）
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());
        } finally {
            DATE_STR.remove();
        }
    }

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        String fgTypeName = fgType.name().toLowerCase();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s", fgType, seqNo);
        log.info("文件配置内容subBizSerial:{}", subBizSerial);
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileGwNotifyReq).build();
    }

    @Override
    protected String getBank() {
        return BankEnum.ZYXFBANKV4.name();
    }
}
