package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.listhub.common.vo.DataTagBo;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.common.vo.ListContentPageVo;
import cn.caijiajia.listhub.feignclient.ListhubFeignclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 名单平台服务
 * 共用状态码
 * 0： 未做了某事(未出让，未诉讼)
 * 1:  已做了某事
 * 2： 不确定
 *
 * @author zengfan
 * @date 2023/11/10
 */
@Service
@Slf4j
public class ListHubService {

    public static final String LAWSUIT = "lawsuit";
    public static final String CLEARED = "cleared";
    public static final String NEW_CLEARED = "newCleared";
    public static final String PROCEEDING = "proceeding";
    public static final String TRANSFER = "transfer";
    @Resource
    private CustomerCenterOperationConfigs configs;

    @Resource
    private ListhubFeignclient listhubFeignclient;

    /**
     * 查询订单诉讼状态
     * <p>
     * 0 ：订单诉讼已结清
     * 1 ：订单未诉讼
     * 2 ：是否诉讼未确定
     * 3 ：诉讼中
     * 4 ：诉讼未结清
     */
    public int orderLawsuitStatusCheck(String orderNo) {
        Map<String, String> closeAccountCodeMap = configs.getCloseAccountCodeMap();
        String configCode = closeAccountCodeMap.get(LAWSUIT);
        ListContentPageVo listContentPageVo;
        try {
            listContentPageVo = getContentList(orderNo, LAWSUIT);
        } catch (Exception e) {
            return 2;
        }
        /*
         * REQ-25917 贷后产品确认：
         * 1、同一个订单在名单平台只会有一条数据，不会有多条；
         * 2、所有名单数据(包括新数据及历史数据)都存在标签，不存在没有标签的情况；
         * 3、新数据只有诉讼中和诉讼-已结清两种，且一个订单只会有一个标签；
         * 4、历史数据有“诉讼”，“未结清”，“已结清"三种，且前两种可能存在同一个订单中，只要包含“已结清”即为诉讼结清；
         */
        if (listContentPageVo == null || CollectionUtils.isEmpty(listContentPageVo.getContentList())) {
            return 1;
        }

        List<DataTagBo> dataTagList = getDataTagBos(listContentPageVo);
        // 1. 无标签, 默认为已结清
        if (CollectionUtils.isEmpty(dataTagList)) {
            return 0;
        }

        List<String> tagNames = dataTagList.stream()
                .map(DataTagBo::getTagsName)
                .collect(Collectors.toList());
        // 老数据已结清标签 - 包含"已结清"标签，则认为已结清
        Map<String, String> tagMap = configs.getCloseAccountLabelMap().get(configCode);

        String clearedTag = tagMap.get(CLEARED);
        if (tagNames.contains(clearedTag)) {
            return 0;
        }
        // 新数据已结清标签 - 包含"诉讼-已结清"标签，则认为已结清
        String newClearedTag = tagMap.get(NEW_CLEARED);
        if (tagNames.contains(newClearedTag)) {
            return 0;
        }
        // 3. 新数据诉讼中标签 - 包含"诉讼中"标签, 则认为诉讼中
        String proceedingTag = tagMap.get(PROCEEDING);
        if (tagNames.contains(proceedingTag)) {
            return 3;
        }

        // 存在其他标签，当前标识为未结清
        return 4;
    }

    /**
     * 获取数据标签列表。
     *
     * @param listContentPageVo 包含内容列表的页面视图对象，此对象通过解构获取第一个内容列表项，进而获取数据标签列表。
     * @return 返回一个数据标签业务对象列表。
     */
    private static List<DataTagBo> getDataTagBos(ListContentPageVo listContentPageVo) {
        // 从页面视图对象中获取第一个内容列表项
        if (CollectionUtils.isEmpty(listContentPageVo.getContentList())) {
            return null;
        }
        ListContentBo listContentBo = listContentPageVo.getContentList().get(0);
        // 获取第一个内容列表项中的数据标签列表
        return listContentBo.getDataTag();
    }

    /**
     * 查询订单出让状态
     * <p>
     * 0 ：出让未结清
     * 1 ：出让已结清
     * 2 ：未确定
     */
    public int orderTransferStatusCheck(String orderNo) {
        Map<String, String> closeAccountCodeMap = configs.getCloseAccountCodeMap();
        String configCode = closeAccountCodeMap.get(TRANSFER);
        ListContentPageVo listContentPageVo;
        try {
            listContentPageVo = getContentList(orderNo, TRANSFER);
        } catch (Exception e) {
            return 2;
        }
        /*
         * 1、无名单平台数据默认 出让未结清
         * 2、有数据无标签认为 出让未结清
         * 3、有出让结清标签则认为出让结清，无则认为 出让未结清
         */
        if (listContentPageVo == null || CollectionUtils.isEmpty(listContentPageVo.getContentList())) {
            return 0;
        }

        List<DataTagBo> dataTagList = getDataTagBos(listContentPageVo);
        // 1. 无标签, 默认为出让未结清
        if (CollectionUtils.isEmpty(dataTagList)) {
            return 0;
        }

        List<String> tagNames = dataTagList.stream()
                .map(DataTagBo::getTagsName)
                .collect(Collectors.toList());
        Map<String, String> tagMap = configs.getCloseAccountLabelMap().get(configCode);
        String clearedTag = tagMap.get(CLEARED);
        if (tagNames.contains(clearedTag)) {
            return 1;
        }
        // 存在其他标签，当前标识为 出让未结清
        return 0;
    }

    /**
     * 获取内容列表。
     *
     * @param orderNo 订单号，用于查询内容列表。
     * @param type    类型标识，根据不同的类型查询不同的内容列表。
     * @return ListContentPageVo 内容列表页面视图对象，包含查询到的内容信息。
     */
    private ListContentPageVo getContentList(String orderNo, String type) {
        // 从配置中获取关闭账户码的映射
        Map<String, String> closeAccountCodeMap = configs.getCloseAccountCodeMap();
        // 根据类型参数从映射中获取对应的配置码
        String configCode = closeAccountCodeMap.get(type);

        ListContentPageVo listContentPageVo;
        try {
            // 调用外部服务获取内容列表
            listContentPageVo = listhubFeignclient.getContentList(1, 1, configCode, orderNo, null, null);
        } catch (Exception e) {
            // 记录调用异常日志
            log.warn("调用名单平台异常,code:{},orderNo:{}", configCode, orderNo);
            throw e;
        }
        return listContentPageVo;
    }
}
