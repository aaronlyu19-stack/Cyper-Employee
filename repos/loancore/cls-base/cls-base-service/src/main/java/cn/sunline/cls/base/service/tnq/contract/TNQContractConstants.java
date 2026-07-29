package cn.sunline.cls.base.service.tnq.contract;

import com.google.common.collect.ImmutableSet;

/**
 * @author Lisy
 * @date 2017年5月10日
 * @version 1.0 
 */
public class TNQContractConstants {
	//抵质押信息查询维度
	//房
	public static final String MORT_ATTACH_H = "H";
	//车
	public static final String MORT_ATTACH_C = "C";
	//票据
	public static final String MORT_ATTACH_B = "B";

	//合同
	public static final String QUERY_RANGE_C = "C";
	// 合同+借据
	public static final String QUERY_RANGE_L = "L";
	// 合同+借据+期供
	public static final String QUERY_RANGE_T = "T";
	// 借据条数，只返回count，不返回loan数据
	public static final String QUERY_RANGE_LC = "LC";
	// 合同+借据+期供+bnp
	public static final String QUERY_RANGE_B = "B";
	public static final ImmutableSet<String> vaildQueryRange =
			ImmutableSet.of(QUERY_RANGE_C, QUERY_RANGE_L, QUERY_RANGE_T, QUERY_RANGE_B);
	//新合同查询维度
	public static final ImmutableSet<String> vaildQueryRangeNew =
			ImmutableSet.of(QUERY_RANGE_L, QUERY_RANGE_T, QUERY_RANGE_LC);
	
	//合同查询扩展字段
	public static final String QUERY_LOAN_COUNT = "LOAN";


	// 无附件
	public static final String ATTACHMENT_N = "N";
	// 银行卡
	public static final String ATTACHMENT_B = "B";
	// 默认银行卡
	public static final String ATTACHMENT_D = "D";
	// 商品订单
	public static final String ATTACHMENT_G = "G";
	// 抵押房产
	public static final String ATTACHMENT_H = "H";
	// 抵押车
	public static final String ATTACHMENT_C = "C";
	public static final ImmutableSet<String> vaildAttachment =
			ImmutableSet.of(ATTACHMENT_N, ATTACHMENT_B, ATTACHMENT_D, ATTACHMENT_G, ATTACHMENT_H, ATTACHMENT_C);

	// 所以合同
	public static final String CONTR_STATUS_A = "A";
	// 有效
	public static final String CONTR_STATUS_Y = "Y";
	// 无效
	public static final String CONTR_STATUS_N = "N";

	public static final ImmutableSet<String> vaildContrStatus = ImmutableSet.of(CONTR_STATUS_A, CONTR_STATUS_Y, CONTR_STATUS_N);

}
