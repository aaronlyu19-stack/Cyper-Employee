//package cn.sunline.cls.own.surface.api.trade;
//
//import java.io.File;
//import java.util.List;
//import java.util.Map;
//
//import cn.sunline.cls.infrastructure.shared.model.ClsBankFlow;
//import cn.sunline.cls.infrastructure.shared.model.ClsFile;
//import cn.sunline.cls.own.surface.api.trade.protocol.BankFlowImportReq;
//import cn.sunline.dbs.PageInfo;
//
///** 
// * <p>银行流水导入</p>
// * @version 1.0 2017年3月15日 Zcoup 修改内容:初版
// */ 
//public interface IBankFlowImportSurface {
//	
//    /** 
//     * <p>分页查询流水导入信息</p>
//     * <p>date：2017年3月15日下午3:02:35</p>
//     * @author Zcoup
//     * @param param
//     * @param pageInfo
//     * @return
//     */
//    PageInfo<ClsBankFlow> queryBankFlowPaging(BankFlowImportReq param, PageInfo<ClsBankFlow> pageInfo);
//    
//    /** 
//     * <p>银行流水导入</p>
//     * <p>date：2017年3月18日下午5:54:26</p>
//     * @author Zcoup
//     * @param files
//     * @param bankCode
//     * @param bankMap
//     * @param exts
//     * @param saveDateStr
//     */
//    String importBankFlow(List<File> files, String bankCode, Map<String, String> bankMap, String[] exts, String saveDateStr);
//    
//    /** 
//     * <p>保存流水导入文件信息</p>
//     * <p>date：2017年3月27日下午3:30:49</p>
//     * @author Zcoup
//     * @param files
//     */
//    List<ClsFile> saveFiles(List<File> files, String[] exts, String saveDateStr);
//    
//    ClsFile queryTargetFile(Long fileId);
//
//    PageInfo<ClsFile> queryFilePaging(ClsFile param, PageInfo<ClsFile> pageInfo);
//}
