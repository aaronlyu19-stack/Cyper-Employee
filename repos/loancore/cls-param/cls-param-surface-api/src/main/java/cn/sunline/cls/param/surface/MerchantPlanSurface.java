package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.def.MerchantPlan;
import cn.sunline.cls.param.surface.api.protocol.item.MerchantPlanItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 参数 Surface 接口
 * </p>
 *
 * @version 1.0 2019-05-14 修改内容:初版
 */
public interface MerchantPlanSurface {


    /**
     * 查询参数列表
     *
     * @param request
     * @param clazz
     * @return
     * @throws Exception
     */
    FetchResponse getFetchResponst(FetchRequest request, Class<?> clazz) throws Exception;


    /**
     * 根据商户计划代码查询此商户是否可用
     *
     * @param channelCd
     * @return
     */
    MerchantPlan queryByMerchantPlanItemCd(String channelCd);

    void save(MerchantPlanItem merchantPlan);

    /**
     * 修改商户计划
     *
     * @param merchantPlan
     */
    void edit(MerchantPlanItem merchantPlan);


    /**
     * 根据商户计划代码批量删除记录
     *
     * @param mulctTableCds
     */
    void del(List<String> merchantPlanCds);


    /**
     * 根据商户计划代码查询,初始化修改数据
     *
     * @param channelCd
     * @return
     */
    MerchantPlanItem queryMerchantPlanItemForEdit(String channelCd);

    /***
     * 查询所有的商戶计划数据，生成map集合
     * @return
     */

    Map<String, String> getMerchantCodeAndNameMap();

    /***
     * 查询所有的商戶计划数据，生成map集合
     * @return
     */
    Map<String, String> getSelectMerchantPlanData();

}
