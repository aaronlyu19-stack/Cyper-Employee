package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.clientview.service.PageCacheService;
import cn.caijiajia.cms.common.resp.PageResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponentData;
import cn.caijiajia.hbloandeal.lend.layout.PageLayoutLendInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 页面布局获取服务类
 *
 * @author gyk
 * @date 2024/9/19 3:14 PM
 */
@Slf4j
@Service
public class PageLayoutService {

    @Autowired
    private PageCacheService pageCacheService;

    /**
     * 调用cms 获取页面布局
     *
     * @param scene    页面类型
     * @param category 业务归属
     * @return List<LendLayoutComponent>  组件列表
     */
    public PageLayoutLendInfo doQueryPageInfo(String category, String scene, String lendProcessVersion) {
        try {
            CopyOnWriteArrayList<LendLayoutComponent> lendLayoutComponents = new CopyOnWriteArrayList();
            PageResp pageResp = pageCacheService.queryPageInfo(ParameterThreadLocal.getRequestChannel(), category,
                    scene, lendProcessVersion);
            if (null != pageResp && CollectionUtils.isNotEmpty(pageResp.getComponents())) {
                log.info("调用cms获取页面布:页面类型-{},业务归属-{},数据-{}", scene, category, JSON.toJSONString(pageResp.getComponents()));
                pageResp.getComponents().forEach(x -> {
                    LendLayoutComponent component = new LendLayoutComponent();
                    component.setComponentKey(x.getComponentBizKey());
                    component.setComponentType(x.getComponentType());
                    component.setComponentOrder(Integer.valueOf(x.getComponentOrder()));
                    component.setComponentData(JSON.parseObject(JSON.toJSONString(x.getComponentData(), SerializerFeature.DisableCircularReferenceDetect), LendLayoutComponentData.class));
                    lendLayoutComponents.add(component);
                });
                return PageLayoutLendInfo.builder()
                        .lendLayoutComponentList(lendLayoutComponents)
                        .events(pageResp.getEvents())
                        .layoutCode(pageResp.getLayoutCode())
                        .layoutVersion(pageResp.getVersion())
                        .build();
            }
            log.error("调用cms获取页面布局为null:页面类型-{},业务归属-{}", scene, category);
        } catch (Exception e) {
            log.error("调用cms获取页面布局异常:页面类型-{},业务归属-{}", scene, category, e);
        }
        return null;
    }

}
