//package cn.sunline.cls.own.surface.api.trade;
//
//import java.io.File;
//import java.util.List;
//import java.util.Map;
//
//import cn.sunline.common.shared.query.FetchRequest;
//import cn.sunline.common.shared.query.FetchResponse;
//
///** 
// * <p>银行流水导入</p>
// * @version 1.0 2017年3月15日 Zcoup 修改内容:初版
// */ 
//public interface BankFlowImportSurface {
//	
//	/** 
//	 * <p>
//	 * 银行流水导入数据列表
//	 * </p>
//	 * @param request
//	 * @return
//	 * @throws Exception
//	 */
//	FetchResponse<?> queryClsFileList(FetchRequest request) throws Exception;
//
//	String importBankFlow(List<File> files, String bankCode, Map<String, String> bankMap, String[] exts,
//			String saveDateStr) throws Exception;
//
//	List<ClsFile> saveFiles(List<File> files, String[] exts, String saveDateStr);
//	
//	/** 
//	 * 查询CLS_BANK_FLOW : 对公银行流水表列表
//	 */
//	FetchResponse<?> queryClsBankFlowList(FetchRequest request) throws Exception;
//
//	ClsFile queryTargetFile(Long fileId) throws Exception;
//}
