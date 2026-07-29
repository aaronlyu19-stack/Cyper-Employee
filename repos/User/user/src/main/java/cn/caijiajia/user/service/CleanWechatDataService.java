package cn.caijiajia.user.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.constant.*;
import cn.caijiajia.user.common.req.CleanWechatDetailReq;
import cn.caijiajia.user.common.req.CleanWechatLogReq;
import cn.caijiajia.user.common.req.CleanWechatOperateReq;
import cn.caijiajia.user.common.resp.CleanWechatDetailPageResp;
import cn.caijiajia.user.common.resp.CleanWechatLogPageResp;
import cn.caijiajia.user.domain.UserWechatDataDetail;
import cn.caijiajia.user.domain.UserWechatDataDetailExample;
import cn.caijiajia.user.domain.UserWechatDataLog;
import cn.caijiajia.user.domain.UserWechatDataLogExample;
import cn.caijiajia.user.mapper.UserWechatDataDetailMapper;
import cn.caijiajia.user.mapper.UserWechatDataLogMapper;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReader;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.assertj.core.util.Lists;
import org.assertj.core.util.Sets;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Slf4j
@Service
public class CleanWechatDataService {

    @Value("${user.clean.wechat.bucketName}")
    private String bucketName;

    @Resource
    private S3Service s3Service;

    @Resource
    private UserWechatDataLogMapper userWechatDataLogMapper;

    @Resource
    private UserWechatDataDetailMapper userWechatDataDetailMapper;

    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Resource
    private DistributedLock distributedLock;

    public String uploadFileToS3ByType(MultipartFile multipartFile) {
        if (multipartFile == null) {
            return null;
        }
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));
        String folder = UserConstants.CLEAN_WECHAT;
        try {
            File file = File.createTempFile(getBatchNo(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), file);
            s3Service.uploadFile(bucketName, folder, file);
            return folder + "/" + file.getName();
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new CjjClientException(ErrorCodes.FILE_UPLOAD_ERROR_CODE, ErrorCodes.FILE_UPLOAD_ERROR_MSG);
        }
    }

    private String getBatchNo() {
        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + " 00:00:00";
        int count = 0;
        try {
            UserWechatDataLogExample example = new UserWechatDataLogExample();
            example.createCriteria().andCreatedAtGreaterThanOrEqualTo(DateUtils.parseDate(date, "yyyy-MM-dd HH:mm:ss"));
            count = userWechatDataLogMapper.countByExample(example);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return DateFormatUtils.format(new Date(), "yyyyMMdd") + "_" + String.format("%03d", (count + 1));
    }

    public CleanWechatLogPageResp getUserWechatDataLogs(CleanWechatOperateReq cleanWechatOperateReq) {
        UserWechatDataLogExample example = new UserWechatDataLogExample();
        example.setOrderByClause(UserConstants.ORDER_BY_CREATED_DESC);
        PageHelper.startPage(cleanWechatOperateReq.getPageNum(), cleanWechatOperateReq.getPageSize());
        List<UserWechatDataLog> wechatDataLogList = userWechatDataLogMapper.selectByExample(example);

        PageInfo<UserWechatDataLog> pageInfo = new PageInfo<>(wechatDataLogList);
        PageInfo<CleanWechatLogPageResp.CleanWechatLogData> pageData = new PageInfo<>(buildCleanWechatLogData(wechatDataLogList));

        return CleanWechatLogPageResp.builder()
                .pageData(pageData.getList())
                .pageTotal(pageInfo.getTotal())
                .build();
    }

    private List<CleanWechatLogPageResp.CleanWechatLogData> buildCleanWechatLogData(List<UserWechatDataLog> userWechatDataLogs) {
        List<CleanWechatLogPageResp.CleanWechatLogData> wechatLogDataList = Lists.newArrayList();
        userWechatDataLogs.forEach(wechatDataLog -> {
            CleanWechatLogPageResp.CleanWechatLogData cleanWechatLogData = new CleanWechatLogPageResp.CleanWechatLogData();
            BeanUtils.copyProperties(wechatDataLog, cleanWechatLogData);
            CleanWechatAuditEnum wechatAuditEnum = CleanWechatAuditEnum.changeCleanWechatAudit(wechatDataLog.getAuditStatus());
            cleanWechatLogData.setAuditStatus(wechatAuditEnum != null ? wechatAuditEnum.getDesc() : null);
            wechatLogDataList.add(cleanWechatLogData);
        });
        return wechatLogDataList;
    }

    public List<UserWechatDataDetail> getUserWechatDataDetailByBatchNo(String batchNo){
        UserWechatDataDetailExample example = new UserWechatDataDetailExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        return userWechatDataDetailMapper.selectByExample(example);
    }

    public void addUserWechatDataLog(CleanWechatLogReq cleanWechatLogReq) {
        cleanWechatLogReq.setUid(delRepeat(cleanWechatLogReq.getUid()));
        cleanWechatLogReq.setOpenId(delRepeat(cleanWechatLogReq.getOpenId()));

        String batchNo = saveUserWechatDataLog(cleanWechatLogReq);
        // 发起流程
        sendProcess(batchNo, ParameterThreadLocal.getName(), cleanWechatLogReq);
    }

    private String saveUserWechatDataLog(CleanWechatLogReq cleanWechatLogReq) {
        String batchNo = getBatchNo();
        try {
            UserWechatDataLog record = new UserWechatDataLog();
            Date date = new Date();
            record.setBatchNo(batchNo);
            record.setAuditStatus(CleanWechatAuditEnum.AUDITING.name());

            int totalNum = 0;
            String data = null;
            if (StringUtils.isNotBlank(cleanWechatLogReq.getFileUrl())) {
                data = cleanWechatLogReq.getFileUrl();
                totalNum = getCsvFileDetail(data).size();
            } else if (StringUtils.isNotBlank(cleanWechatLogReq.getUid())) {
                totalNum = cleanWechatLogReq.getUid().split(",").length;
                data = cleanWechatLogReq.getUid();
            } else if (StringUtils.isNotBlank(cleanWechatLogReq.getOpenId())) {
                totalNum = cleanWechatLogReq.getOpenId().split(",").length;
                data = cleanWechatLogReq.getOpenId();
            }
            record.setType(cleanWechatLogReq.getType());
            record.setTotalNum(totalNum);
            record.setSuccessNum(0);
            record.setFailNum(0);
            record.setCreatedAt(date);
            record.setUpdatedAt(date);
            record.setOperator(ParameterThreadLocal.getName());
            record.setUserData(data);
            userWechatDataLogMapper.insertSelective(record);
        } catch (Exception e) {
            log.error("微信注销用户清数据, 提交数据失败:{}", e);
            throw new CjjClientException(ErrorCodes.ADD_CLEAN_WECHAT_ERROR_CODE, ErrorCodes.ADD_CLEAN_WECHAT_ERROR_MSG);
        }
        return batchNo;
    }

    private String delRepeat(String str) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        log.info("微信注销用户清数据:{}", str);
        String replace = StrUtil.trim(str).replace("，", ",");
        Set<String> set = Sets.newHashSet(Arrays.asList(replace.split(",")));
        return StringUtils.join(set, ",");
    }

    public Set<String> getCsvFileDetail(String fileUrl) {
        Set<String> openidList = Sets.newHashSet();
        // 记录openid所在列
        int n = 0;
        try {
            InputStream inputStream = downloadFile(fileUrl);
            File file = File.createTempFile(UUID.randomUUID().toString(), ".csv");
            FileUtils.copyInputStreamToFile(inputStream, file);
            CsvReader reader = CsvUtil.getReader();
            CsvData data = reader.read(file);
            List<CsvRow> rows = data.getRows();
            for (CsvRow csvRow : rows) {
                if (csvRow.getRawList().size() == 0) {
                    break;
                }
                // 查找openid所在列
                if (n == 0) {
                    for (int i = 0; i <= csvRow.getRawList().size(); i++) {
                        if (UserConstants.CLEAN_WECHAT_DATA_OPENID.equals(csvRow.getRawList().get(i).trim().toLowerCase())) {
                            n = i;
                            break;
                        }
                    }
                }
                String text = StrUtil.trim(csvRow.get(n));
                if (text.length() > 6) {
                    openidList.add(text);
                }
            }
        } catch (Exception e){
            log.error("解析s3数据失败:{}", e);
        }
        return openidList;
    }

    private InputStream downloadFile(String fileUrl) {
        String[] file = fileUrl.split("/");
        return s3Service.downloadFile(bucketName, UserConstants.CLEAN_WECHAT, file[1]);
    }

    private void sendProcess(String batchNo, String operator, CleanWechatLogReq cleanWechatLogReq) {
        Map<String, Object> map = Maps.newHashMap();
        map.put("BATCHNO", batchNo);
        map.put("TYPE", cleanWechatLogReq.getType());
        String data = "";
        List<String> attachments = Lists.newArrayList();
        if (StringUtils.isNotBlank(cleanWechatLogReq.getFileUrl())) {
            data = cleanWechatLogReq.getFileUrl();
            InputStream inputStream = downloadFile(cleanWechatLogReq.getFileUrl());
            attachments = Lists.newArrayList(batchNo + ".csv," + Base64.encode(inputStream));
        } else if (StringUtils.isNotBlank(cleanWechatLogReq.getUid())) {
            data = cleanWechatLogReq.getUid();
        } else if (StringUtils.isNotBlank(cleanWechatLogReq.getOpenId())) {
            data = cleanWechatLogReq.getOpenId();
        }
        map.put("DETAIL", data);
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("dataMap", JSON.toJSONString(map));
        try {
            ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                    .processKey(UserConstants.CLEAN_WECHAT_DATA_PROCESS_KEY)
                    .issue(operator + DateFormatUtils.format(new Date(), "yyyy-MM-dd") + "发起的【微信注销用户清数据】流程")
                    .description("微信注销用户清数据")
                    .summary("清除微信数据-批次号:" + batchNo)
                    .attachments(attachments)
                    .variables(variables)
                    .build();
            flowplusFeignDelegator.startProcess(processInstanceReq);
        } catch (Exception e) {
            // 发送工单失败, 更改记录为失败状态
            UserWechatDataLog record = new UserWechatDataLog();
            record.setAuditStatus(CleanWechatAuditEnum.FAILED.name());
            updateCleanWechatLog(batchNo, record);
            log.error("微信注销用户清数据, 发起工单失败:{}", e);
        }
    }

    public CleanWechatDetailPageResp getUserWechatDataDetails(CleanWechatDetailReq cleanWechatDataReq) {
        UserWechatDataDetailExample example = new UserWechatDataDetailExample();
        UserWechatDataDetailExample.Criteria criteria = example.createCriteria();

        if (cleanWechatDataReq.getBatchNo() != null) {
            criteria.andBatchNoEqualTo(cleanWechatDataReq.getBatchNo());
        }
        if (StringUtils.isNotBlank(cleanWechatDataReq.getBindStatus())) {
            criteria.andBindStatusEqualTo(cleanWechatDataReq.getBindStatus());
        }
        if (StringUtils.isNotBlank(cleanWechatDataReq.getExecuteStatus())) {
            criteria.andStatusEqualTo(cleanWechatDataReq.getExecuteStatus());
        }
        example.setOrderByClause(UserConstants.ORDER_BY_CREATED_DESC);
        PageHelper.startPage(cleanWechatDataReq.getPageNum(), cleanWechatDataReq.getPageSize());
        List<UserWechatDataDetail> wechatDataDetailList = userWechatDataDetailMapper.selectByExample(example);

        PageInfo<UserWechatDataDetail> pageInfo = new PageInfo<>(wechatDataDetailList);
        PageInfo<CleanWechatDetailPageResp.UserWechatDetailData> pageData = new PageInfo<>(buildCleanWechatDetailData(wechatDataDetailList));

        return CleanWechatDetailPageResp.builder()
                .pageData(pageData.getList())
                .pageTotal(pageInfo.getTotal())
                .build();
    }

    private List<CleanWechatDetailPageResp.UserWechatDetailData> buildCleanWechatDetailData(List<UserWechatDataDetail> userWechatDataDetails) {
        List<CleanWechatDetailPageResp.UserWechatDetailData> wechatLogDataList = Lists.newArrayList();
        userWechatDataDetails.forEach(wechatDataDetail -> {
            CleanWechatDetailPageResp.UserWechatDetailData cleanWechatLogData = new CleanWechatDetailPageResp.UserWechatDetailData();
            BeanUtils.copyProperties(wechatDataDetail, cleanWechatLogData);

            CleanWechatBindEnum cleanWechatBindEnum = CleanWechatBindEnum.changeCleanWechatBind(wechatDataDetail.getBindStatus());
            cleanWechatLogData.setBindStatus(cleanWechatBindEnum != null ? cleanWechatBindEnum.getDesc() : null);
            ExecuteStatusEnum statusEnum = ExecuteStatusEnum.changeExecuteStatusEnum(wechatDataDetail.getStatus());
            cleanWechatLogData.setStatus(statusEnum != null ? statusEnum.getDesc() : null);
            wechatLogDataList.add(cleanWechatLogData);
        });
        return wechatLogDataList;
    }

    public UserWechatDataLog getUserWechatDataLog(String batchNo) {
        UserWechatDataLogExample example = new UserWechatDataLogExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        List<UserWechatDataLog> wechatDataLogs = userWechatDataLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(wechatDataLogs)) {
            return null;
        }
        return wechatDataLogs.get(0);
    }

    public void updateCleanWechatLog(String batchNo, UserWechatDataLog record){
        UserWechatDataLogExample example = new UserWechatDataLogExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        record.setUpdatedAt(new Date());
        userWechatDataLogMapper.updateByExampleSelective(record, example);
    }
}
