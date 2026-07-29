package cn.caijiajia.fundcore.job.lpr.lanhaibank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LprQueryParam;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.lpr.ILprInfoResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/26
 */
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankLprInfoResolveService implements ILprInfoResolveService {

    private static final Integer LPR_INFO_EFFTIVE_INTERVAL = 365;

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    public void saveLprInfo(LprQueryParam lprParam) {
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, lprParam.getBank())).append("/");
        fileNameBuilder.append(ReconciliationConstant.TYPE_LPR).append("/");
        fileNameBuilder.append(DateUtil.format(new Date(),"yyyyMMdd"));
        // S3对账文件路径
        String fileName = fileNameBuilder.toString();
        String fileContent = StringUtils.EMPTY;
        try {
            //下载文件内容
            fileContent = s3FileTransferService.downloadString(fileName, Charset.defaultCharset().name());
            log.info("{}下载LPR文件内容：{}", fileName,fileContent);
        }catch (Exception e){
            log.warn("LPR文件获取失败", e);
            throw new CjjServerException(e);
        }
        //解析文件内容并更新lpr利率
        if (StringUtils.isNotEmpty(fileContent)){
            handleLprFile(ReconciliationConstant.TYPE_LPR,fileContent,lprParam);
        } else {
            log.warn("蓝海银行LPR信息保存失败,文件不存在!");
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    private void handleLprFile(String typeLpr, String fileContent, LprQueryParam lprParam) {
        log.info("lanhaibankLPR文件解析-{}数据:{}", typeLpr ,fileContent);
        try (Scanner scanner = new Scanner(fileContent)) {
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] resultList = str.split("\u0001");
                    //利率类型020  期限单位M 期限数值12 且当前日期大于生效日期
                    if ("020".equals(resultList[1]) &&
                    "M".equals(resultList[4]) && "12".equals(resultList[5]) &&
                            DateUtil.parse(resultList[3]).isBefore(new Date())){
                        // 更新redis中lpr信息
                        LprQueryResult lprQueryResult = new LprQueryResult();
                        lprQueryResult.setPublishDate(DateUtil.format(DateUtil.parse(resultList[3]), "yyyy-MM-dd"));
                        lprQueryResult.setBaseRate(new BigDecimal(resultList[6]).divide(new BigDecimal(100)).setScale(4, RoundingMode.HALF_UP).toString());
                        String lprKey = String.join(":", "fundcore", "lprInfo", lprParam.getBank());
                        redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), LPR_INFO_EFFTIVE_INTERVAL, TimeUnit.DAYS);
                        log.info("Redis save lpr info lprValue = {}", redisClient.get(lprKey));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("蓝海银行LPR文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    @Override
    public LprQueryResult getLprInfo(String bank) {
        return null;
    }

    @Override
    public LprQueryResult getLprInfoDefault(String bank, String DefaultBank) {
        return null;
    }
}
