package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 修复快手在贷民族字段
 */
@Slf4j
@Service
public class KSNationFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;
    //民族前缀
    private static final String NATION_PREFIX = "NATION_";


    /**
     * 重写fixType方法，用于返回问题类型的标识符
     * 此方法用于统一问题类型的命名和识别
     *
     * @return 固定的问题类型字符串，代表了“民族地区学生贷款”问题
     */
    @Override
    public String fixType() {
        return "FIX_KS_LEND_NATION";
    }

    /**
     * 根据作业要求修正用户国籍信息。
     * 该方法通过解析外部数据来更新用户的国籍信息。它首先将外部数据解析为JSON对象，然后提取其中的修复数据列表。
     * 对于列表中的每一项，它再次解析该项的JSON对象，并提取用户的UID和新的国籍信息。
     * 最后，使用这些信息更新用户的国籍。
     *
     * @param externalData 包含需要修复的用户国籍信息的JSON字符串。
     */
    @Override
    public void fixByJob(String externalData) {
        // 解析外部数据字符串为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);

        // 获取JSON对象中的修复数据数组
        JSONArray fixData = jsonObject.getJSONArray("fixData" );

        // 遍历修复数据数组，对每一项进行处理
        fixData.forEach(e->{
            // 将数组项解析为JSON对象
            JSONObject data = JSON.parseObject(String.valueOf(e));

            // 提取用户的UID和新的国籍信息
            String uid = data.getString("uid");
            String nation = data.getString("nation");
            String channel = data.getString("channel");

            // 更新用户的国籍信息
            updateNation(uid, nation, channel);
        });
    }


    /**
     * 使用动态规划方式修复数据。
     * 该方法通过异步方式调用父类方法修复数据，具体修复过程涉及从OSS文件中获取数据并根据特定规则进行修复。
     * 使用外部数据作为修复依据，对外部数据的格式有一定的要求，包括但不限于uid和nation字段。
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
                fix(dataLineMap.get("uid"), dataLineMap.get("nation"), dataLineMap.get("channel"));
            });
        });
    }


    /**
     * 根据用户UID和民族代码，更新用户民族信息
     * 此方法首先判断给定的民族代码是否有效，如果有效，则直接更新用户民族信息
     * 如果民族代码无效，尝试从用户的最新申请日志中获取民族代码，并进行更新
     *
     * @param uid 用户UID
     * @param nation 民族代码
     */
    public void fix(String uid,String nation, String channel){
        if(StringUtils.isNotBlank(nation)){
            updateNation(uid,nation, channel);
        }else {
            UserApplyLog userApplyLogByUidLatest = userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid, channel);
            if(Objects.nonNull(userApplyLogByUidLatest) && StringUtils.isNotBlank(userApplyLogByUidLatest.getApplyInfo())){
                String outerNation = (String) JSONPath.read(userApplyLogByUidLatest.getApplyInfo(), "$.extendData.originRequest.data.basic_info.nation");
                String innerNation = nationConvert(outerNation);
                if (StringUtils.isNotBlank(innerNation) && !"-9999".equals(innerNation)) {
                    updateNation(uid,innerNation, channel);
                }
            }
        }
    }

    private void updateNation(String uid, String nation, String channel){
        // 构建用户申请信息保存请求
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(uid)
                .nation(nation)
                .build();
        // 调用远程服务保存用户申请信息
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,channel);
        log.info("channel[{} ]updateNation,{}",channel,JSON.toJSONString(userApplyInfoSaveReq));
    }

    /**
     * 根据传入的处理对象，将其民族字段转换为对应的民族描述。
     *
     * @param originalNation 处理对象，包含需要转换的民族字段。
     * @return 返回转换后的民族描述，如果找不到匹配的民族则返回null。
     */
    public String nationConvert(String originalNation) {
        for (KsqbNation ksqbNation : KsqbNation.values()) {
            if (ksqbNation.name().equals(NATION_PREFIX + originalNation)) {
                // 找到匹配的民族，返回其描述
                return ksqbNation.getDesc();
            }
        }
        //默认返回
        return null;
    }
}
