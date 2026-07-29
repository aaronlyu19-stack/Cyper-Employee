package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.dal.mybatis.model.ExtendInfo;
import cn.hutool.json.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 渠道扩展参数相关方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/23
 */
public interface IExtendInfoService {


    /**
     * 保存渠道扩展信息
     *
     * @param channel   渠道
     * @param bizSerial 业务流水号,授信时为uid,借款时为订单号
     * @param scene     场景 CREDIT：授信,LEND：借款
     * @param extMap    扩展参数
     */
    void saveExtendInfos(String channel, String bizSerial, String scene, Map<String, Object> extMap);

    /**
     * 获取输入项
     *
     * @param channel   渠道
     * @param bizSerial 业务流水号,授信时为uid,借款时为订单号
     * @param scene     场景 CREDIT：授信,LEND：借款
     * @return
     */
    JSONObject fetchFuture(String channel, String bizSerial, String scene);
}
