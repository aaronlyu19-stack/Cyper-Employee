package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 修复乐享借在贷收入字段
 */
@Slf4j
@Service
public class LxjIncomeFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;




    /**
     * 重写fixType方法，用于返回问题类型的标识符
     * 此方法用于统一问题类型的命名和识别
     *
     * @return 固定的问题类型字符串，代表了“收入字段刷新”问题
     */
    @Override
    public String fixType() {
        return "FIX_LXJ_APPLY_INCOME";
    }

    /**
     * 根据作业要求修正用户收入字段信息。
     * 该方法通过解析外部数据来更新用户的收入字段。它首先将外部数据解析为JSON对象，然后提取其中的修复数据列表。
     * 对于列表中的每一项，它再次解析该项的JSON对象，并提取用户的UID和新的收入字段信息。
     * 最后，使用这些信息更新用户的收入字段。
     *
     * @param externalData 包含需要修复的用户收入字段信息的JSON字符串。
     */
    @Override
    public void fixByJob(String externalData) {
        // 解析外部数据字符串为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        if(jsonObject == null){
            return;
        }
        // 获取JSON对象中的修复数据数组
        JSONArray fixData = jsonObject.getJSONArray("fixData" );

        // 遍历修复数据数组，对每一项进行处理
        fixData.forEach(e->{
            // 将数组项解析为JSON对象
            JSONObject data = JSON.parseObject(String.valueOf(e));

            // 提取用户的UID和新的收入信息
            String uid = data.getString("uid");
            String channel = data.getString("channel");
            String income = data.getString("income");


            // 更新用户的收入信息
            updateIncome(uid, channel, income);
        });
    }


    /**
     * 使用动态规划方式修复数据。
     * 该方法通过异步方式调用父类方法修复数据，具体修复过程涉及从OSS文件中获取数据并根据特定规则进行修复。
     * 使用外部数据作为修复依据，对外部数据的格式有一定的要求，包括但不限于uid和income字段。
     *
     * @param externalData 外部数据，用于修复数据的依据。
     */
    @Override
    public void fixByDp(String externalData) {
        // 调用父类的异步修复方法，传入外部数据和一个回调函数
        super.fixAsync(externalData, () -> {
            // 在父类的修复完成后，从OSS文件中获取数据并进行进一步修复
            super.fixFromOssFile(externalData, dataLineMap -> {
                // 提取数据行中的uid和nation字段，然后调用本类的fix方法进行数据修复
                fix(dataLineMap.get("uid"), dataLineMap.get("channel"), dataLineMap.get("income"));
            });
        });
    }


    /**
     * 根据用户UID和收入代码，更新用户收入信息
     * @param uid 用户UID
     * @param income 收入字段
     */
    public void fix(String uid, String channel,String income){
        if(StringUtils.isNotBlank(income)){
            updateIncome(uid,channel,income);
        }
    }

    private void updateIncome(String uid, String channel, String income){
        CustomerReq customerReq = new CustomerReq();
        try {
            customerReq.setUid(uid);
            customerReq.setChannel(channel);
            customerReq.setScene(SceneEnum.CHANNEL_SUPPLEMENT.name());
            customerReq.setIncome(income);//转换月收入
            customerReq.setBizSerial(UUID.randomUUID().toString());
            applyCenterDelegator.supplementInformation(customerReq);
            log.info("channel[{} ]updateIncome,{}",channel,JSON.toJSONString(customerReq));
        } catch (Exception e) {
            log.error("channel[{} ]updateIncome error,{}",channel,JSON.toJSONString(customerReq),e);
        }

    }
}
