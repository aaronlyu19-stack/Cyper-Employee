package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntry;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-16
 * Time: 12:00 下午
 * @author liuxinkai
 */
public class HierarchyContentcomparisonUtil {
    public static  boolean HierarchyContentcomparison(HierarchyRepaymentEntry befor,HierarchyRepaymentEntry after){
        if(befor.getHierarchyRepaymentEntryCode().equals(after.getHierarchyRepaymentEntryCode())){
            if(befor.getHierarchyRepaymentEntryDesciption().equals(after.getHierarchyRepaymentEntryDesciption())){
                if(befor.getHierarchyRepaymentEntryName().equals(after.getHierarchyRepaymentEntryName())){
                    if(befor.getHierarchyRepaymentEntryOrder().equals(after.getHierarchyRepaymentEntryOrder())){
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
