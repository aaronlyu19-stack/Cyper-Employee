package cn.caijiajia.fundcore.service.fundcore.configuration;

import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.fundcore.bo.config.QueryDictConfigBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 字典服务类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class DictConfigService {

    @Autowired
    private DictClient dictClient;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    private static String ROOT_DICT_CODE = "fund_trade_resp_code";

    /**
     * 根据响应码和状态码设置返回值
     *
     * @param queryDictConfigBo
     * @return
     */
    public StatusEnum getTradeStatusByCode(QueryDictConfigBo queryDictConfigBo) {

        if (queryDictConfigBo.getOriginStatus() != null || Strings.isNullOrEmpty(queryDictConfigBo.getBizType()) || Strings.isNullOrEmpty(queryDictConfigBo.getFundRespCode())
                || Strings.isNullOrEmpty(queryDictConfigBo.getFundStatusCode())) {
            return Optional.ofNullable(queryDictConfigBo.getOriginStatus()).orElse(StatusEnum.PROCESS);
        }

        // 根据业务类型、资方、响应码、状态码获取匹配的状态
        Map<StatusEnum, DictItem> statusDictItemMap = getMatchDictItem(queryDictConfigBo);

        if (statusDictItemMap.values().size() == 0) {
            return Optional.ofNullable(queryDictConfigBo.getOriginStatus()).orElse(StatusEnum.PROCESS);
        } else if (statusDictItemMap.values().size() == 1) {
            return statusDictItemMap.keySet().stream().iterator().next();
        } else if (Strings.isNullOrEmpty(queryDictConfigBo.getFundRespMsg()) && statusDictItemMap.values().size() > 1) {
            // 如果没有respMsg，根据同一对respCode和statusCode 存在超过1个，应该是业务配置有误，需要返回处理中
            log.error("fund respCode match more than one {}, {}", queryDictConfigBo.getBank(), queryDictConfigBo.getFundRespCode());
            return Optional.ofNullable(queryDictConfigBo.getOriginStatus()).orElse(StatusEnum.PROCESS);
        }

        // 走到这里，说明配置了多个，需要根据respMsg再去匹配，再根据respMsg从map中找到最合适的dictItem
        List<Map.Entry<StatusEnum, DictItem>> matchItemByRespMsg = statusDictItemMap.entrySet().stream().map(entry -> {
            DictItem dictItem = getMatchChildItem(entry.getValue(), queryDictConfigBo.getFundRespMsg());
            return dictItem != null ? entry : null;
        }).collect(Collectors.toList());

        // 如果根据respMsg匹配到，则返回对于的状态码
        if (matchItemByRespMsg.size() == 1) {
            return matchItemByRespMsg.get(0).getKey();
        }

        return Optional.ofNullable(queryDictConfigBo.getOriginStatus()).orElse(StatusEnum.PROCESS);
    }


    /**
     * 根据资方、响应码、状态码 返回匹配的状态
     *
     * @param queryDictConfigBo
     * @return
     */
    private Map<StatusEnum, DictItem> getMatchDictItem(QueryDictConfigBo queryDictConfigBo) {

        // 获取当前资方的配置 获取成功、失败、处理中的任意一个配置
        DictItem fundDictItem = dictClient.getDictItem(ROOT_DICT_CODE, queryDictConfigBo.getBank());
        if (fundDictItem == null || Strings.isNullOrEmpty(queryDictConfigBo.getBizType())) {
            return null;
        }

        // 根据业务类型获取业务类型下的子配置
        DictItem bizTypeDictItem = getMatchChildItem(fundDictItem, queryDictConfigBo.getBizType());
        if (bizTypeDictItem == null) {
            return null;
        }

        Map<StatusEnum, DictItem> statusDictItemMap = new HashMap<>(4);

        // 根据响应码、状态码、响应信息去匹配 最终状态

        Optional<DictItem> successOptional = getMatchItemByResponse(bizTypeDictItem, StatusEnum.SUCCESS.name(), queryDictConfigBo);
        successOptional.ifPresent(successDictItem -> statusDictItemMap.put(StatusEnum.SUCCESS, successDictItem));

        // 失败字典配置
        Optional<DictItem> failOptional = getMatchItemByResponse(bizTypeDictItem, StatusEnum.FAIL.name(), queryDictConfigBo);
        failOptional.ifPresent(failDictItem -> statusDictItemMap.put(StatusEnum.FAIL, failDictItem));

        // 不存在字典配置
        Optional<DictItem> notExistsOptional = getMatchItemByResponse(bizTypeDictItem, StatusEnum.NOT_EXIST.name(), queryDictConfigBo);
        notExistsOptional.ifPresent(notExistsDictItem -> statusDictItemMap.put(StatusEnum.NOT_EXIST, notExistsDictItem));

        return statusDictItemMap;
    }

    private Optional<DictItem> getMatchItemByResponse(DictItem parentDictItem, String statusName, QueryDictConfigBo queryDictConfigBo) {
        DictItem statusDictItem = getMatchChildItem(parentDictItem, statusName);

        if (statusDictItem == null || CollectionUtils.isEmpty(statusDictItem.getChildren())) {
            return Optional.empty();
        }

        // 1、获取当前资方的响应码，获取配置
        DictItem respCodeDictItem = getMatchChildItem(statusDictItem, queryDictConfigBo.getFundRespCode());
        if (respCodeDictItem != null) {
            // 2、获取响应码下面的状态码
            return respCodeDictItem.getChildren().stream().filter(item -> queryDictConfigBo.getFundStatusCode().equals(item.getDictItemName())).findFirst();
        }

        return Optional.empty();
    }

    /**
     * 传入dictItem的子节点中，与itemCode匹配的item
     *
     * @param parentDictItem 传入的父
     * @param itemName
     * @return
     */
    private DictItem getMatchChildItem(DictItem parentDictItem, String itemName) {
        List<DictItem> dictItems = parentDictItem.getChildren().stream()
                .filter(item -> itemName.equals(item.getDictItemName()))
                .collect(Collectors.toList());
        if (dictItems.size() != 1) {
            return null;
        }

        return dictItems.get(0);
    }

}
