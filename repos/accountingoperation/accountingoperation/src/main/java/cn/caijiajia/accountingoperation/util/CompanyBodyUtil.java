package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.loan.common.constants.CompanyBodyEnum;

/**
 * Created by zhangfulong on 18/12/17.
 */
public class CompanyBodyUtil {

    public static boolean companyMatchOrderNo(String orderNo, String companyBody) {
        return (orderNo.startsWith(CompanyBodyEnum.JXD.getOrderPrefix()) && !CompanyBodyEnum.JXD.toString().equals(companyBody))
                || (!orderNo.startsWith(CompanyBodyEnum.JXD.getOrderPrefix()) && CompanyBodyEnum.JXD.toString().equals(companyBody));
    }

    public static boolean companyMatchUid(String uid, String companyBody) {
        return (uid.startsWith(CompanyBodyEnum.JXD.getUidPrefix()) && !CompanyBodyEnum.JXD.toString().equals(companyBody))
                || (!uid.startsWith(CompanyBodyEnum.JXD.getUidPrefix()) && CompanyBodyEnum.JXD.toString().equals(companyBody));
    }

    public static boolean collectionAccountMatchUid(String uid, String collectionAccount) {
        return (uid.startsWith(CompanyBodyEnum.JXD.getUidPrefix()) && !collectionAccount.startsWith(CompanyBodyEnum.JXD.getOrderPrefix()))
                || (!uid.startsWith(CompanyBodyEnum.JXD.getUidPrefix()) && collectionAccount.startsWith(CompanyBodyEnum.JXD.getOrderPrefix()));
    }

}
