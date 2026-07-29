package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.personas.common.req.ContactSaveForm;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.xiaoleilu.hutool.date.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/*
 * 推送撞库手机号
 * */
@JobInfo
public class RepushAcessMobileJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private AccessLogWrapMapper accessLogWrapMapper;
    @Resource
    private PersonasFeignClient personasFeignClient;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    @Override
    public JobResult execute(String externalData) {
        PageInfo<AccessLog> pageList = null;
        //job每小时执行一次，每次推送上个一分钟的数据
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String currentMinute = sdf.format(new Date());
        Date beginTime = null;
        Date endTime = null;
        String channel = null;
        Integer pageSize = null;
        try {
            beginTime = new Date(sdf.parse(currentMinute).getTime() - 60 * 1000);
            endTime = new Date(sdf.parse(currentMinute).getTime() - 1 * 1000);
            if (StringUtils.isNotBlank(externalData)) {
                JSONObject exterArgument = null;
                exterArgument = JSON.parseObject(externalData);
                String starStr = exterArgument.getString("startTime");
                beginTime = DateUtil.parse(starStr);
                String endtr = exterArgument.getString("endTime");
                endTime = DateUtil.parse(endtr);
                channel = exterArgument.getString("channel");
                pageSize = exterArgument.getInteger("pageSize");

            }
        } catch (Exception e) {
        }
        if (pageSize == null) pageSize = 10;
        int page = 1;
        do {
            try {
                pageList = this.selectPage(channel, beginTime, endTime, page, pageSize);
            } catch (Exception e) {
                logger.warn("分页查询异常....", e);
                page++;
                continue;
            }


            try {
                List<ContactSaveForm> contactSaveForms = new ArrayList<>();
                for (AccessLog accessLog :
                        pageList.getList()) {

                    JSONObject extInfo = JSONObject.parseObject(accessLog.getExtInfo());
                    String uid = extInfo.getJSONObject("inputdata").getString("uid");
                    String mobile = accessLog.getMobile();
                    ContactSaveForm contactSaveForm = new ContactSaveForm();
                    contactSaveForm.setUid(uid);
                    contactSaveForm.setSourceSystem("channelcore");
                    contactSaveForm.setSourceScene("SOURCE_SCENE_14");
                    ContactSaveForm.PhoneInfo phoneInfo = new ContactSaveForm.PhoneInfo();
                    phoneInfo.setPhone(mobile);
                    phoneInfo.setPhoneType("PHONE_TYPE_COMPARE_PHONE");
                    phoneInfo.setUserRelation("USER_RELATION_SELF");
                    phoneInfo.setExtendInfo(JSON.toJSONString(ImmutableMap.of("channel", accessLog.getChannel())));
                    phoneInfo.setCreatedAt(accessLog.getCreatedAt());
                    contactSaveForm.setList(Lists.newArrayList(phoneInfo));
                    contactSaveForms.add(contactSaveForm);
                }
                if (CollectionUtils.isNotEmpty(contactSaveForms)) {
                    logger.info("推送撞库日志手机号报文：{}", JSON.toJSON(contactSaveForms));
                    contactSaveBatch(contactSaveForms);
                }
            } catch (Exception e) {
                logger.warn("推送撞库日志手机号异常", e);
            }
            page++;
        } while (pageList != null && pageList.isHasNextPage());

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }

    //查找符合条件的撞库记录
    private PageInfo<AccessLog> selectPage(String channel, Date beginTime,
                                           Date endTime, int page, int size) {
        PageMethod.startPage(page, size);
        List<AccessLog> list = accessLogWrapMapper.findAcessLogHour(channel, beginTime, endTime);
        logger.info("查询到撞库日志数目：{}", list.size());
        return new PageInfo<>(list);
    }


    /**
     * 批量保存撞库手机号
     * 该方法根据配置决定使用旧版还是新版的保存逻辑
     *
     * @param contactSaveForms 联系人保存表单列表，包含了需要保存的联系人信息
     */
    public void contactSaveBatch(List<ContactSaveForm> contactSaveForms) {
        // 判断是否开启新版批量保存联系人的灰度开关
        boolean contactSaveBatchV2 = configsUtil.commonInGray(CommonGraySwitch.CONTACT_SAVE_BATCH_V2, null,null);

        if (BooleanUtils.isTrue(contactSaveBatchV2)) {
            // 如果开启了新版逻辑，调用contactSaveBatchNew方法处理
            contactSaveBatchNew(contactSaveForms);
        } else {
            // 否则，调用personasFeignClient的contactSaveBatch方法，使用旧版逻辑处理
            personasFeignClient.contactSaveBatch(contactSaveForms);
        }
    }

    /**
     * 批量保存新联系方式
     * 该方法接收一个联系方式保存表单的列表，将其转换为批量保存联系集合请求列表，并调用接口进行批量保存
     * 主要目的是为了处理多个联系信息的批量录入工作，提高数据处理效率
     *
     * @param contactSaveForms 联系方式保存表单的列表，包含了需要批量保存的联系信息
     */
    private void contactSaveBatchNew(List<ContactSaveForm> contactSaveForms) {
        // 将联系信息保存表单转换为联系集合保存请求列表
        List<ContactCollectionSaveReq> contactCollectionForms = contactSaveForms.stream()
                .map(contactSaveForm -> {
                    ContactCollectionSaveReq contactCollectionSaveReq = new ContactCollectionSaveReq();
                    // 复制联系信息保存表单的属性到联系集合保存请求对象
                    BeanUtils.copyProperties(contactSaveForm, contactCollectionSaveReq);
                    // 解析并设置渠道信息，从扩展信息中提取渠道
                    contactCollectionSaveReq.setChannel(JSON.parseObject(contactSaveForm.getList().get(0).getExtendInfo()).getString("channel"));
                    // 转换并设置来源场景
                    contactCollectionSaveReq.setSourceScene(ContactSourceSceneEnum.covertSourceScene(contactSaveForm.getSourceScene()));
                    // 处理电话信息列表，将其转换为适合的格式
                    List<ContactCollectionSaveReq.PhoneInfo> phoneInfoList = contactSaveForm.getList().stream()
                            .map(phone -> {
                                ContactCollectionSaveReq.PhoneInfo phoneInfo = new ContactCollectionSaveReq.PhoneInfo();
                                // 复制电话信息的属性
                                BeanUtils.copyProperties(phone, phoneInfo);
                                phoneInfo.setPhoneType(PhoneTypeEnum.valueOf(phone.getPhoneType()));
                                phoneInfo.setUseRelation(ContactRelationEnum.valueOf(phone.getUserRelation()));
                                return phoneInfo;
                            }).collect(Collectors.toList());
                    contactCollectionSaveReq.setPhoneInfoList(phoneInfoList);
                    return contactCollectionSaveReq;
                }).collect(Collectors.toList());
        // 调用接口进行批量保存联系集合
        customerContactFeignClientProxy.saveContactCollectionBatch(contactCollectionForms);
    }


}
