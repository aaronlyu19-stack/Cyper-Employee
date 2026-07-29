//package cn.sunline.job;
//
//import cn.caijiajia.schedulerplus.client.JobCodeMessages;
//import cn.caijiajia.schedulerplus.client.JobExecutor;
//import cn.caijiajia.schedulerplus.client.JobInfo;
//import cn.caijiajia.schedulerplus.client.JobResult;
//import cn.sunline.cls.own.service.api.tnm.proto.TermFixReq;
//import cn.sunline.cls.own.service.api.tnm.proto.TermFixResp;
//import cn.sunline.common.KC;
//import cn.sunline.common.constant.Constants;
//import cn.sunline.rpc.common.txn.process.CommonProcessor;
//import com.alibaba.fastjson.JSONObject;
//import org.apache.commons.lang3.StringUtils;
//import org.junit.Assert;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//
///**
// * <pre>
// * 自动修复job
// * </pre>
// *
// * @author wangtaotao
// * @date 2022/2/22
// */
//@JobInfo(jobName = "saveTermFixJob")
//public class SaveTermFixJob extends JobExecutor {
//    public Logger log = LoggerFactory.getLogger(getClass());
//
//    @Autowired
//    @Qualifier("saveTermFix")
//    private CommonProcessor saveTermFix;
//
//    @Override
//    public JobResult execute(String externalData) {
//        try {
//            if (StringUtils.isNotBlank(externalData)) {
//                KC.threadLocal.setCurrentOrg(Constants.ORG);
//                TermFixReq req = JSONObject.parseObject(externalData, TermFixReq.class);
//                TermFixResp termFixResp = (TermFixResp) saveTermFix.process(req);
//                Assert.assertNotNull(termFixResp);
//                Assert.assertEquals("S_000", termFixResp.getRespCode());
//            }
//        } catch (Exception e) {
//            log.error("自动修复job异常", e);
//            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
//        }
//        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
//    }
//}
