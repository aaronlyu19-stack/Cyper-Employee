package cn.sunline.cls.param.surface.impl;
//package cn.sunline.cls.param.surface.impl;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.alibaba.fastjson.JSON;
//
//import cn.sunline.cls.base.facility.constants.Constants;
//import cn.sunline.cls.param.def.FundPlan;
//import cn.sunline.cls.param.def.FundPlanSub;
//import cn.sunline.cls.param.service.ParameterFacility;
//import cn.sunline.cls.param.surface.IFundPartnerSurface;
//import cn.sunline.cls.param.surface.IFundPlanSurface;
//import cn.sunline.cls.param.surface.api.protocol.item.FundPlanItem;
//import cn.sunline.cls.param.surface.api.protocol.item.FundPlanSubItem;
//import cn.sunline.common.KC;
//import cn.sunline.common.exception.ProcessException;
//import cn.sunline.common.shared.query.FetchRequest;
//import cn.sunline.common.shared.query.FetchResponse;
//
//@Service
//public class FundPlanSurfaceImpl implements IFundPlanSurface {
//
//    private Logger logger = LoggerFactory.getLogger(getClass());
//
//    @Autowired
//    private ParameterFacility parameterFacility;
//    @Autowired
//    private IFundPartnerSurface fundPartnerSurface;
//
//    /**
//     * 查询所有的资金计划数据，生成map集合
//     */
//    @Override
//    public Map<String, String> getSelectFundPlanData() {
//        Map<String, String> res = new HashMap<String, String>();
//        List<FundPlan> list = parameterFacility.retrieveParameterObjectList(FundPlan.class);
//        for (FundPlan fp : list) {
//            res.put(fp.fundPlanCd, fp.fundPlanName);
//        }
//        return res;
//    }
//
//    @Override
//    public FetchResponse<?> queryblockCodeList(FetchRequest request, Class<?> clazz) {
//        logger.debug("查询资金计划表格数据，参数fundPlanCd={}，fundPlanName={}", request.getParameter(FundPlanItem.P_FUND_PLAN_CD), request.getParameter(FundPlanItem.P_FUND_PLAN_NAME));
//        List<FundPlan> fundPlans = new ArrayList<FundPlan>();
//        if (StringUtils.isNotBlank(request.getParameter(FundPlanItem.P_FUND_PLAN_CD)) && StringUtils.isBlank(request.getParameter(FundPlanItem.P_FUND_PLAN_NAME))) {
//            FundPlan fundPlan = parameterFacility.retrieveParameterObject(request.getParameter(FundPlanItem.P_FUND_PLAN_CD).trim(), FundPlan.class);
//            if (null != fundPlan)
//                fundPlans.add(fundPlan);
//        } else {
//            fundPlans = parameterFacility.retrieveParameterObjectList(FundPlan.class);
//        }
//        List<FundPlanItem> list = new ArrayList<FundPlanItem>();
//        if (fundPlans.size() > 0) {
//            for (FundPlan fundPlan : fundPlans) {
//                if (StringUtils.isNotBlank(request.getParameter(FundPlanItem.P_FUND_PLAN_CD)) && !fundPlan.fundPlanCd.contains(request.getParameter(FundPlanItem.P_FUND_PLAN_CD).trim()))
//                    continue;
//                if (StringUtils.isNotBlank(request.getParameter(FundPlanItem.P_FUND_PLAN_NAME)) && !fundPlan.fundPlanName.contains(request.getParameter(FundPlanItem.P_FUND_PLAN_NAME).trim()))
//                    continue;
//                list.add(this.conversionToPage(fundPlan));
//            }
//        }
//        logger.debug("筛选后数据{}条", list.size());
//        FetchResponse<FundPlanItem> fundPlanItemFetchResponse = new FetchResponse<>();
//        int startRow = (request.getPage() - 1) * request.getPageSize();
//        int endRow = startRow + request.getPageSize() - 1;
//        endRow = endRow > list.size() ? list.size() : endRow;
//        fundPlanItemFetchResponse.setRows(list.subList(startRow,endRow));
//        fundPlanItemFetchResponse.setTotal(list.size());
//        return fundPlanItemFetchResponse;
//    }
//
//    /**
//     * 资金计划标签转换
//     *
//     * @param data
//     * @return
//     */
//    @SuppressWarnings("unchecked")
//    private Map<String, List<String>> cacheSelectData(String data) {
//        logger.debug("资金计划标签转换开始...");
//        Map<String, List<String>> map = new HashMap<>();
//        Map<String, String[]> map1 = KC.json.reSerializerNoType(data, Map.class, new Class[] { String.class, String[].class });
//        for (String key : map1.keySet()) {
//            List<String> list = new ArrayList<>();
//            if (StringUtils.isNoneBlank(key)) {
//                list = Arrays.asList(map1.get(key));
//            } else {
//                list = null;
//            }
//            map.put(key, list);
//        }
//        return map;
//    }
//
//
//    /**
//     * <p>资金计划转换为定义对象</p>
//     * <p>date：2017年6月19日下午2:40:49</p>
//     * @author Zcoup
//     * @param item
//     * @return
//     */
//    private FundPlan conversionToDb(FundPlanItem item) {
//        FundPlan fundPlan = new FundPlan();
//        fundPlan.fundPlanCd = item.getFundPlanCd();
//        fundPlan.fundPlanName = item.getFundPlanName();
//        fundPlan.description = item.getDescription();
//        fundPlan.cooperationMode = item.getCooperationMode();
//        return fundPlan;
//    }
//
//    /**
//     * <p>资金计划定义对象转换为页面展示对象</p>
//     * <p>date：2017年6月19日下午2:41:23</p>
//     * @author Zcoup
//     * @param fundPlan
//     * @return
//     */
//    private FundPlanItem conversionToPage(FundPlan fundPlan) {
//        FundPlanItem item = new FundPlanItem();
//        item.setFundPlanCd(fundPlan.fundPlanCd);
//        item.setFundPlanName(fundPlan.fundPlanName);
//        item.setDescription(fundPlan.description);
//        item.setCooperationMode(fundPlan.cooperationMode);
//        return item;
//    }
//     
//    @Override
//    @Transactional
//    public void save(FundPlanItem item) {
//        logger.debug("新增保存资金计划");
//        FundPlan fundPlan = this.conversionToDb(item);
//        parameterFacility.addNewParameter(fundPlan.fundPlanCd, fundPlan.fundPlanName, fundPlan);
//    }
//
//     
//    @Override
//    @Transactional
//    public void edit(FundPlanItem item) {
//        logger.debug("编辑保存资金计划");
//        FundPlan fundPlan = parameterFacility.retrieveParameterObject(item.getFundPlanCd(), FundPlan.class);
//        if (null == fundPlan) {
//            logger.debug("修改：找不到资金计划fundPlanCd={}", item.getFundPlanCd());
//            throw new ProcessException("修改：找不到资金计划fundPlanCd=" + item.getFundPlanCd());
//        }
//        fundPlan = this.conversionToDb(item);
//        parameterFacility.updateParameterObject(fundPlan.fundPlanCd, fundPlan.fundPlanName, fundPlan);
//    }
//
//     
//    @Override
//    @Transactional
//    public void del(String[] codes) {
//        logger.debug("删除：资金计划数据fundPlanCds={}", Arrays.toString(codes));
//        if (null != codes) {
//            for (String code : codes) {
//                logger.debug("删除：资金计划：fundPlanCd={}", code);
//                parameterFacility.deleteParameterObject(code, FundPlan.class);
//                Map<String, FundPlanSub> map = parameterFacility.startWithRetrieveParameter(code, FundPlanSub.class);
//                if (null != map) {
//                    logger.debug("删除：资金计划{}的配置fundPartnerCds={}", code, Arrays.toString(map.keySet().toArray()));
//                    for (String key : map.keySet()) {
//                        parameterFacility.deleteParameterObject(key, FundPlanSub.class);
//                    }
//                } else {
//                    logger.debug("删除：资金计划{}没有配置，跳过删除");
//                }
//            }
//        } else {
//            logger.debug("删除：没有传入配置数据");
//            throw new ProcessException("删除：没有传入配置数据");
//        }
//    }
//     
//    @Override
//    public FundPlanItem queryByFundPlanCd(String fundPlanCd) {
//        logger.debug("查询资金计划fundPlanCd={}", fundPlanCd);
//        FundPlan fundPlan = parameterFacility.retrieveParameterObject(fundPlanCd, FundPlan.class);
//        if (null == fundPlan) {
//            logger.debug("查询：找不到资金计划fundPlanCd={}", fundPlanCd);
//            throw new ProcessException("查询：找不到资金计划fundPlanCd=" + fundPlanCd);
//        }
//        FundPlanItem item = this.conversionToPage(fundPlan);
//        return item;
//    }
//
//     
//    @Override
//    public Boolean isFundPlanCdOccupied(String fundPlanCd) {
//        logger.debug("校验：资金代码重复校验");
//        boolean flag = true;
//        FundPlan fundPlan = parameterFacility.retrieveParameterObject(fundPlanCd, FundPlan.class);
//        if (null == fundPlan) {
//            flag = false;
//        }
//        logger.debug("校验：资金代码{}{}", fundPlanCd, flag==true?"可用":"已被占用");
//        return flag;
//    }
//
//     
//    @Override
//    public Map<String, String> getUnselectFundPartnerMap(String fundPlanCd) {
//        Map<String, String> all = fundPartnerSurface.getSelectFundPartnerData();
//        Map<String, FundPlanSub> has = parameterFacility.startWithRetrieveParameter(fundPlanCd, FundPlanSub.class);
//        if (null != has) {
//            Set<String> allKey = all.keySet();
//            Set<String> newHas = new HashSet<String>();
//            for (String key : has.keySet()) {
//                newHas.add(key.split("\\" + Constants.PRODUCT_CD_SPLIT)[1]);
//            }
//            allKey.removeAll(newHas);
//            for (String key : all.keySet()) {
//                if (!allKey.contains(key)) {
//                    all.remove(key);
//                }
//            }
//        }
//        return all;
//    }
//
//    // ===================配置代码===================
//
//    /**
//     * <p>资金计划配置转换成定义对象</p>
//     * <p>date：2017年6月19日下午2:42:46</p>
//     * @author Zcoup
//     * @param item
//     * @return
//     */
//    private FundPlanSub conversionSubToDb(FundPlanSubItem item) {
//        FundPlanSub sub = new FundPlanSub();
//        // 利率、比例转化成小数
//        BigDecimal base = new BigDecimal(100);
//
//        sub.fundPartnerCd = item.getFundPartnerCd();
//        // 资金方准入设置
//        sub.coopStatus = item.getCoopStatus();
//        sub.priority = item.getPriority();
//        if (StringUtils.isNotBlank(item.getSingleMinAmt()))
//            sub.singleMinAmt = new BigDecimal(item.getSingleMinAmt());
//        if (StringUtils.isNotBlank(item.getSingleMaxAmt()))
//            sub.singleMaxAmt = new BigDecimal(item.getSingleMaxAmt());
//        if (StringUtils.isNotBlank(item.getDayMaxAmt()))
//            sub.dayMaxAmt = new BigDecimal(item.getDayMaxAmt());
//        if (StringUtils.isNotBlank(item.getMaxYearRate()))
//            sub.maxYearRate = new BigDecimal(item.getMaxYearRate()).divide(base);
//        if (StringUtils.isNotBlank(item.getMinYearRate()))
//            sub.minYearRate = new BigDecimal(item.getMinYearRate()).divide(base);
//        if (StringUtils.isNotBlank(item.getTag()))
//            sub.tag = this.cacheSelectData(item.getTag());
//        // 资金方定价设置
//        if (StringUtils.isNotBlank(item.getFundPartnerInterestRate()))
//            sub.fundPartnerInterestRate = new BigDecimal(item.getFundPartnerInterestRate()).divide(base);
//        if (StringUtils.isNotBlank(item.getAdvRepayFeeSharingRatio()))
//            sub.advRepayFeeSharingRatio = new BigDecimal(item.getAdvRepayFeeSharingRatio()).divide(base);
//        if (StringUtils.isNotBlank(item.getMarginRatio()))
//            sub.marginRatio = new BigDecimal(item.getMarginRatio()).divide(base);
//        if (StringUtils.isNotBlank(item.getSettlementMethod()))
//            sub.settlementMethod = item.getSettlementMethod();
//        if (null != item.getMonthSettleDay())
//            sub.monthSettleDay = item.getMonthSettleDay();
//        if (null != item.getEndSettleDay())
//            sub.endSettleDay = item.getEndSettleDay();
//
//        return sub;
//    }
//
//    /**
//     * <p>资金计划配置转换成页面定义对象</p>
//     * <p>date：2017年6月19日下午2:43:25</p>
//     * @author Zcoup
//     * @param sub
//     * @return
//     */
//    private FundPlanSubItem conversionSubToPage(FundPlanSub sub) {
//        FundPlanSubItem item = new FundPlanSubItem();
//        // 利率、比例转化成百分比
//        BigDecimal base = new BigDecimal(100);
//
//        item.setFundPartnerCd(sub.fundPartnerCd);
//        // 资金方准入设置
//        item.setCoopStatus(sub.coopStatus);
//        item.setPriority(sub.priority);
//        item.setSingleMinAmt(sub.singleMinAmt==null?"":sub.singleMinAmt.toString());
//        item.setSingleMaxAmt(sub.singleMaxAmt==null?"":sub.singleMaxAmt.toString());
//        item.setDayMaxAmt(sub.dayMaxAmt==null?"":sub.dayMaxAmt.toString());
//        item.setMaxYearRate(sub.maxYearRate==null?"":sub.maxYearRate.multiply(base).setScale(Constants.RESULT_SCALE, RoundingMode.HALF_UP).toString());
//        item.setMinYearRate(sub.minYearRate==null?"":sub.minYearRate.multiply(base).setScale(Constants.RESULT_SCALE, RoundingMode.HALF_UP).toString());
//        item.setTag(sub.tag==null?"":JSON.toJSONString(sub.tag));
//        // 资金方定价设置
//        item.setFundPartnerInterestRate(sub.fundPartnerInterestRate==null?"":sub.fundPartnerInterestRate.multiply(base).setScale(Constants.RESULT_SCALE, RoundingMode.HALF_UP).toString());
//        item.setAdvRepayFeeSharingRatio(sub.advRepayFeeSharingRatio==null?"":sub.advRepayFeeSharingRatio.multiply(base).setScale(Constants.RESULT_SCALE, RoundingMode.HALF_UP).toString());
//        item.setMarginRatio(sub.marginRatio==null?"":sub.marginRatio.multiply(base).setScale(Constants.RESULT_SCALE, RoundingMode.HALF_UP).toString());
//        item.setSettlementMethod(sub.settlementMethod);
//        if (null != sub.monthSettleDay)
//            item.setMonthSettleDay(sub.monthSettleDay);
//        if (null != sub.endSettleDay)
//            item.setEndSettleDay(sub.endSettleDay);
//
//        return item;
//    }
//
//     
//    @Override
//    public FetchResponse<?> queryFundPlanSub(FetchRequest request,String fundPlanCd) {
//        logger.debug("查询资金计划配置数据");
//        List<FundPlanSubItem> list = new ArrayList<FundPlanSubItem>();
//        Map<String, FundPlanSub> map = parameterFacility.startWithRetrieveParameter(fundPlanCd, FundPlanSub.class);
//        if (null != map) {
//            for (Map.Entry<String, FundPlanSub> entry : map.entrySet()) {
//                // 筛选
//                String fundPartnerCd = entry.getValue().fundPartnerCd.split("\\|")[entry.getValue().fundPartnerCd.split("\\|").length-1];
//                if (StringUtils.isNotBlank(request.getParameter("fundPartnerCd")) && !(fundPartnerCd.contains(request.getParameter("fundPartnerCd").trim())))
//                    continue;
//                if (null != request.getParameter("coopStatus") && !(entry.getValue().coopStatus.toString() == request.getParameter("coopStatus")))
//                    continue;
//                // 筛选通过转换对象并添加返回
//                list.add(this.conversionSubToPage(entry.getValue()));
//            }
//        }
//        int startRow = (request.getPage()-1)*request.getPageSize();
//        int endRow = startRow + request.getPageSize() ;
//        endRow = endRow > list.size() ? list.size() : endRow;
//        FetchResponse fetchFundPlanSub=new FetchResponse<>();
//        fetchFundPlanSub.setRows(list.subList(startRow, endRow));
//        fetchFundPlanSub.setTotal(list.size());
//        return fetchFundPlanSub;
//    }
//
//     
//    @Override
//    @Transactional
//    public String saveSub(FundPlanSubItem item, String fundPlanCd) {
//        logger.debug("新增：保存资金计划配置数据");
//        item.setFundPartnerCd(fundPlanCd + Constants.PRODUCT_CD_SPLIT + item.getFundPartnerCd());
//        FundPlanSub sub = this.conversionSubToDb(item);
//        parameterFacility.addNewParameter(sub.fundPartnerCd, sub.fundPartnerCd, sub);
//        return item.getFundPartnerCd();
//    }
//
//     
//    @Override
//    @Transactional
//    public String editSub(FundPlanSubItem item) {
//        logger.debug("修改：保存资金计划配置数据fundPartnerCd={}", item.getFundPartnerCd());
//        FundPlanSub sub = parameterFacility.retrieveParameterObject(item.getFundPartnerCd(), FundPlanSub.class);
//        if (null == sub) {
//            logger.debug("修改：找不到数据fundPartnerCd={}", item.getFundPartnerCd());
//            throw new ProcessException("修改：找不到数据fundPartnerCd=" + item.getFundPartnerCd());
//        }
//        sub = this.conversionSubToDb(item);
//        parameterFacility.updateParameterObject(sub.fundPartnerCd, sub.fundPartnerCd, sub);
//        return item.getFundPartnerCd();
//    }
//     
//    @Override
//    @Transactional
//    public String[] delSub(String[] codes) {
//        logger.debug("删除：配置数据fundPartnerCd={}", Arrays.toString(codes));
//        if (null != codes) {
//            for (String code : codes) {
//                parameterFacility.deleteParameterObject(code, FundPlanSub.class);
//            }
//        } else {
//            logger.debug("删除：没有传入配置数据");
//            throw new ProcessException("删除：没有传入配置数据");
//        }
//        return codes;
//    }
//
//     
//    @Override
//    public Boolean isSubOccupied(String fundPlanCd, String fundPartnerCd) {
//        logger.debug("校验：配置代码重复校验");
//        boolean flag = false;
//        FundPlanSub sub = parameterFacility.retrieveParameterObject(fundPlanCd + Constants.PRODUCT_CD_SPLIT + fundPartnerCd, FundPlanSub.class);
//        if (null == sub) {
//            flag = true;
//        }
//        logger.debug("校验：配置{}{}", fundPlanCd + Constants.PRODUCT_CD_SPLIT + fundPartnerCd, flag==true?"可用":"已被占用");
//        return flag;
//    }
//}
