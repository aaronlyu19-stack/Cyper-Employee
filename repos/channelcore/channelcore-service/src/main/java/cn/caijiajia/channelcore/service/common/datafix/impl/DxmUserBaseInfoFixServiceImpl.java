package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 修复度小满用户基础信息修复
 */
@Slf4j
@Service
public class DxmUserBaseInfoFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    /**
     * 重写fixType方法，用于返回一个固定的字符串标识符
     * 该方法用于标识当前处理的是用户基本信息的修复操作
     *
     * @return 固定的字符串标识符，用于标记当前操作类型
     */
    @Override
    public String fixType() {
        return "FIX_DXM_USER_BASE_INFO";
    }

    /**
     * 根据作业任务修复数据
     * 该方法接收一个外部数据字符串，解析它并根据解析出的修复数据更新信息
     * 主要处理流程为：解析外部数据为JSON对象 -> 获取修复数据数组 -> 遍历数组，对每一项进行处理 -> 更新基础信息
     *
     * @param externalData 外部数据字符串，格式为JSON，包含需要修复的信息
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
            Map<String,String> dataMap = JSON.parseObject(String.valueOf(e), Map.class);
            // 更新基础信息
            updateBaseInfo(dataMap);
        });
    }


    /**
     * 更新用户基本信息
     *
     * @param data 包含用户信息的数据映射，包括但不限于卡有效期开始日期、卡有效期结束日期、用户ID、民族、发卡机构等。
     *             如果相应的值不存在，默认为null。
     */
    private void updateBaseInfo(Map<String,String> data) {
        // 提取并处理卡有效期开始日期
        String cardValidDateBegin = cardValidDateBegin(data.getOrDefault("cardValidDateBegin",null));
        // 提取并处理卡有效期结束日期
        String cardValidDateEnd = cardValidDateEnd(data.getOrDefault("cardValidDateEnd",null));
        // 构建用户申请信息保存请求
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(data.get("uid")) // 设置用户ID
                .nation(data.getOrDefault("nation", null)) // 设置民族，如果未提供默认为null
                .issueGroup(data.getOrDefault("issueGroup", null)) // 设置发卡机构，如果未提供默认为null
                .cardValidDateBegin(cardValidDateBegin) // 设置卡有效期开始日期
                .cardValidDateEnd(cardValidDateEnd) // 设置卡有效期结束日期
                .build();
        // 如果卡有效期的开始和结束日期均不为空，则设置完整的有效期
        if(StringUtils.isNoneBlank(cardValidDateBegin,cardValidDateEnd)){
            userApplyInfoSaveReq.setCardValidDate(cardValidDateBegin + "-" + cardValidDateEnd);
        }
        // 调用远程服务保存用户申请信息
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,null);
    }



    private String cardValidDateBegin(String cardValidDateBegin){
        if(StringUtils.isNotBlank(cardValidDateBegin)){
            return DateUtil.convert2Str(DateUtil.conver2Date(cardValidDateBegin), DateUtil.THIRD_DATE_FORMAT);
        }
        return null;
    }

    private String cardValidDateEnd(String cardValidDateEnd){
        if(StringUtils.isNotBlank(cardValidDateEnd)){
            return (cardValidDateEnd.contains(DateUtil.LONG_TERM_DESC) ?
                    DateUtil.LONG_TERM_FORMAT_VALUE :
                    DateUtil.convert2Str(DateUtil.conver2Date(cardValidDateEnd), DateUtil.THIRD_DATE_FORMAT));
        }
        return null;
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
            super.fixFromOssFile(externalData, this::updateBaseInfo);
        });
    }



}
