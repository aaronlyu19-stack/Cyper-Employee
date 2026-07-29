package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.io.InputStream;

@JobInfo
public class VivoBluescoreJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Value("classpath:/vivo_bluescore.xlsx")
    private Resource resource;

    @Override
    public JobResult execute(String externalData) {
        InputStream in = null;
        try {
            in = resource.getInputStream();

            XSSFWorkbook sheets = new XSSFWorkbook(in);
            XSSFSheet sheetAt = sheets.getSheetAt(0);
            // 循环获取每一行数据
            for (int i = 1; i < sheetAt.getPhysicalNumberOfRows(); i++) {
                XSSFRow row = sheetAt.getRow(i);
                String cuid = row.getCell(1).getStringCellValue();
                String blueScore = row.getCell(2).getStringCellValue();
                try {
                    UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByCuidAndChannel(cuid, "VIVO");
                    if (userApplyLog != null && StringUtils.isNotEmpty(userApplyLog.getApplyInfo())) {
                        JSONObject applyInfo = JSONObject.parseObject(userApplyLog.getApplyInfo());
                        JSONObject channelParams = applyInfo.getJSONObject("channelParams")==null?new JSONObject():applyInfo.getJSONObject("channelParams");
                        if (!blueScore.equals(channelParams.getString("api_appen_audit_apply_vivo_blue_score"))) {
                            channelParams.put("api_appen_audit_apply_vivo_blue_score", blueScore);
                            applyInfo.put("channelParams",channelParams);
                            userApplyLog.setApplyInfo(JSON.toJSONString(applyInfo));
                            userApplyLogWrapMapper.updateByPrimaryKeySelective(userApplyLog);
                            logger.info("VIVO更新存量小蓝分，cuid：{}", cuid);
                        }else{
                            logger.info("VIVO无需更新小蓝分，cuid：{}", cuid);
                        }
                    }
                } catch (Exception e) {
                    logger.warn("更新存量小蓝分异常，cuid：{}", cuid);
                }
            }
        } catch (Exception e) {
            logger.error("处理小蓝分历史数据异常", e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
