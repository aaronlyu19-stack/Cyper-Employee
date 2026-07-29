package cn.caijiajia.repayfront.middleware.magic.impl;

import cn.caijiajia.magicconf.common.bo.TagBo;
import cn.caijiajia.magicconf.common.constant.GroupConfig;
import cn.caijiajia.magicconf.feignclient.MagicconfFeignClient;
import cn.caijiajia.magicquery.constant.CommonConstant;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.repayfront.middleware.magic.IMagicQuery;
import cn.caijiajia.repayfront.middleware.magic.dto.MagicTagComponent;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Slf4j
@Service
public class MagicQueryImpl implements IMagicQuery {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private MagicconfFeignClient magicconfFeignClient;

    @Override
    public List<MagicTagComponent> magicTagList(String magicTagKey) {
        Args.notBlank(magicTagKey, "magicTagKey");

        GroupConfig groupConfig = magicconfFeignClient.treeList(magicTagKey, null);
        if (groupConfig == null || CollectionUtils.isEmpty(groupConfig.getLabelConfigs())) {
            LOGGER.warn(null, LogPayLoad.of("魔方标签组获取接口响应异常", magicTagKey));
            return Lists.newArrayList();
        }
        return groupConfig.getLabelConfigs().stream()
            .filter(Objects::nonNull)
            .map(this::buildMagicTagComponent)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private Optional<MagicTagComponent> buildMagicTagComponent(TagBo tagBo) {
        MagicTagComponent component = new MagicTagComponent();
        component.setKey(tagBo.getTagKey());
        component.setCaption(tagBo.getTagKey() + " [" + tagBo.getTagName() + "]");

        if (StringUtils.isBlank(component.getKey()) || StringUtils.isBlank(component.getCaption())) {
            LOGGER.warn(null, LogPayLoad.of("魔方标签组获取接口响应异常", tagBo));
            return Optional.empty();
        }
        return Optional.of(component);
    }

    @Override
    public List<Pair<String, Boolean>> magicTagContained(String uid, List<String> magicKeyList) {
        Args.notBlank(uid, "uid");
        Args.notEmpty(magicKeyList, "magicKeyList");

        Map<String, Object> map = Maps.newHashMap();
        map.put("uid", uid);
        //返回报文样例{"code":200,"data":{"t_efuel_r_off_usr_grp_tqj_lan_uid_002":{"code":200,"message":"OK","value":false},"t_efuel_r_off_usr_grp_tqj_lan_uid_003":{"code":200,"message":"OK","value":true},"t_efuel_r_off_usr_grp_tqj_lan_uid_001":{"code":200,"message":"OK","value":true}}}
        CommonResponseV2 resp = safetyGetValue(uid, magicKeyList, map);
        if (resp.getCode().intValue() != CommonConstant.CODE_200.intValue()) {
            LOGGER.warn(null, LogPayLoad.of("魔方标签取数接口响应异常", resp.getCode() + ":" + resp.getMessage()));
        }
        List<Pair<String, Boolean>> pairList = Lists.newArrayList();
        resp.getData().forEach((key, data) -> {
            if (data == null || data.getCode() != CommonConstant.CODE_200.intValue()) {
                LOGGER.warn(null, LogPayLoad.of("魔方标签取数接口单个key取值异常：" + key, data));
                pairList.add(Pair.of(key, false));
                return;
            }
            if (data.getValue() != null) {
                boolean value = BooleanUtils.toBoolean(data.getValue().toString());
                pairList.add(Pair.of(key, value));
            } else {
                LOGGER.warn(null, LogPayLoad.of("魔方标签取数接口单个key取值异常：" + key, data));
                pairList.add(Pair.of(key, false));
            }
        });
        return pairList;
    }

    private CommonResponseV2 safetyGetValue(String uid, List<String> magicKeyList, Map<String, Object> map) {
        CommonResponseV2 resp = magicQueryApiService.getValuesV2(uid, magicKeyList, map);
        if (resp == null || resp.getCode() == null) {
            resp = new CommonResponseV2();
            resp.setCode(500);
            resp.setMessage("未知错误，请检查");
        }
        if (resp.getData() == null) {
            resp.setData(Maps.newHashMap());
        }

        return resp;
    }

}
