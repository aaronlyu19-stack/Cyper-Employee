package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateResultDto;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 文件处理实现标准方法
 */
@Slf4j
@Service
public class StandardFundCertificateFileService extends FundCertificateFileService {

    /**
     * 申请文件标准路径
     */
    private static final String LOAN_APPLY_BASE_PATH = "app_loan/${bank}/loan/in";
    private static final String SETTLE_APPLY_BASE_PATH = "app_loan/${bank}/settle/in";
    private static final String COMPENSATION_APPLY_BASE_PATH = "app_loan/${bank}/compensation/in";

    /**
     * 回盘文件标准路径
     */
    private static final String LOAN_APPLY_OUT_BASE_PATH = "app_loan/${bank}/loan/out";
    private static final String SETTLE_APPLY_OUT_BASE_PATH = "app_loan/${bank}/settle/out";
    private static final String COMPENSATION_APPLY_OUT_BASE_PATH = "app_loan/${bank}/compensation/out";

    @Resource
    private Configs configs;

    @Resource
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public String buildFileContent(List<StageOrder> orderList, FundCertificateDto certificateDto) {
        if (orderList.isEmpty()) {
            return "";
        }
        Map<String, Object> confMap = (Map<String, Object>) configs.getCertificateApplyFileConf().get(certificateDto.getBank());
        // 根据bank获取配置
        String certType = getCertType(certificateDto);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(confMap));
        String lineTemplate = jsonObject.getString(certType + "_TEMPLATE");
        JSONObject env = jsonObject.getJSONObject("_envConf");
        List<String> lineList = new ArrayList<>();
        for (StageOrder stageOrder : orderList) {
            log.info("StandardFundCertificateFileService.buildFileContent: stageOrderNo = {}", stageOrder.getStageOrderNo());
            lineList.add(buildLine(lineTemplate, stageOrder, env));
        }
        return String.join("\n", lineList);
    }

    private String buildLine(String lineTemplate, StageOrder order, JSONObject env) {
        JSONObject obj = JSONObject.parseObject(JSONObject.toJSONString(order));
        if (env != null) {
            obj.putAll(env);
        }
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(order.getUid());
        if (userApplyInfo == null) {
            userApplyInfo = new UserApplyInfoResp();
        }
        JSONObject user = JSONObject.parseObject(JSONObject.toJSONString(userApplyInfo));
        obj.putAll(user);
        for (Map.Entry<String, Object> e : obj.entrySet()) {
            String old = "${" + e.getKey() + "}";
            if (lineTemplate.contains(old)) {
                String value = e.getValue() == null ? "" : String.valueOf(e.getValue());
                lineTemplate = lineTemplate.replace(old, value);
            }
        }
        return lineTemplate;
    }

    /**
     * 标准凭证申请路径
     * @author bazhandao
     * @date 2023-06-06
     * @param certificateDto
     * @return
     */
    @Override
    public String buildOssPath(FundCertificateDto certificateDto) {
        Date date = new Date();
        String batchNo = UuidUtils.getUuid().substring(0, 10);
        String suffixName = batchNo + "_" + DateUtils.dateToString(date, "yyyyMMddmmss") + ".txt";
        if (certificateDto.isOnSettle()) {
            return SETTLE_APPLY_BASE_PATH.replace("${bank}", certificateDto.getBank()) + "/" + DateUtils.dateToString(date, "yyyyMMdd") + "/JQZM_" + suffixName;
        } else if (certificateDto.isOnSubstitute()) {
            return COMPENSATION_APPLY_BASE_PATH.replace("${bank}", certificateDto.getBank()) + "/" + DateUtils.dateToString(date, "yyyyMMdd") + "/DCZM_" + suffixName;
        } else if (certificateDto.isOnLending()) {
            return LOAN_APPLY_BASE_PATH.replace("${bank}", certificateDto.getBank()) + "/" + DateUtils.dateToString(date, "yyyyMMdd") + "/FKZM_" + suffixName;
        }
        throw new RuntimeException("未知的凭证类型!");
    }

    @Override
    public List<FundCertificateResultDto> parseBackFile(String bank, Date date, String applyType) {
        Map<String, Object> confMap = (Map<String, Object>) configs.getCertificateApplyFileConf().get(bank);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(confMap));
        String dateStr = DateUtils.dateToString(date, "yyyyMMdd");
        // 回盘文件路径
        String path;
        // 回盘文件行数据下标配置
        JSONObject dataIndex;
        // 回盘文件名关键字
        String resultFileNameKeyword;
        if (LOAN.equals(applyType)) {
            path = LOAN_APPLY_OUT_BASE_PATH.replace("${bank}", bank) + "/" + dateStr;
            dataIndex = jsonObject.getJSONObject("RESULT_INDEX_LOAN");
            resultFileNameKeyword = jsonObject.getString("RESULT_FILE_NAME_KEYWORD_LOAN");
        } else if (COMPENSATION.equals(applyType)) {
            path = COMPENSATION_APPLY_OUT_BASE_PATH.replace("${bank}", bank) + "/" + dateStr;
            dataIndex = jsonObject.getJSONObject("RESULT_INDEX_COMPENSATION");
            resultFileNameKeyword = jsonObject.getString("RESULT_FILE_NAME_KEYWORD_COMPENSATION");
        } else if (SETTLE.equals(applyType)) {
            path = SETTLE_APPLY_OUT_BASE_PATH.replace("${bank}", bank) + "/" + dateStr;
            dataIndex = jsonObject.getJSONObject("RESULT_INDEX_SETTLE");
            resultFileNameKeyword = jsonObject.getString("RESULT_FILE_NAME_KEYWORD_SETTLE");
        } else {
            throw new RuntimeException("未知的凭证类型!");
        }
        if (dataIndex == null) {
            throw new RuntimeException("未配置回盘结果下标,bank=" + bank + ",applyType=" + applyType);
        }
        log.info("凭证证明回盘文件处理,bank={},date={},applyType={},path={}", bank, dateStr, applyType, path);
        // 回盘文件分割符
        String separator = jsonObject.getString("RESULT_LINE_SEPARATOR");
        JSONObject statusMap = jsonObject.getJSONObject("STATUS_MAP");
        List<String> lines = readFileLine(path, resultFileNameKeyword);
        List<FundCertificateResultDto> dtoList = new ArrayList<>();
        for (String line : lines) {
            if (StringUtils.isBlank(line)) {
                continue;
            }
            log.info("凭证证明回盘文件处理,行解析,path={}, line={}", path, line);
            String [] arr = line.split(separator, -1);
            Map<String, String> result = new HashMap<>();
            try {
                for (Map.Entry<String, Object> e : dataIndex.entrySet()) {
                    String key = e.getKey();
                    int index = dataIndex.getIntValue(key);
                    result.put(key, arr[index]);
                }
            } catch (Exception e) {
                log.error("凭证证明回盘文件处理,行解析出错,path={}, line={}", path, line, e);
                continue;
            }
            String status = statusMap.getString(result.get("status"));
            if (status != null) {
                result.put("status", status);
            }
            FundCertificateResultDto dto = FundCertificateResultDto.builder()
                    .certType(applyType)
                    .bankFileDate(DateUtils.dateToString(date, "yyyyMMdd"))
                    .loanNo(result.get("loanNo"))
                    .msg(result.get("msg"))
                    .filePath(result.get("fileName"))
                    .status(result.get("status"))
                    .build();
            if ("SUCCESS".equals(dto.getStatus())) {
                dto.setMsg(null);
                dto.setFilePath(path + "/" + dto.getFilePath() + ".pdf");
            } else {
                dto.setFilePath(null);
            }
            dtoList.add(dto);
        }
        return dtoList;
    }

    @Override
    public Set<String> getSupportBanks() {
        Map<String, Object> confMap = configs.getCertificateApplyFileConf();
        return confMap.keySet();
    }

    @Override
    public boolean isSupport(String bank) {
        return getSupportBanks().contains(bank);
    }
}
