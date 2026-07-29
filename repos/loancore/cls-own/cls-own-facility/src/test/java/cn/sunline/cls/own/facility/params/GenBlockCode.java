//package cn.sunline.cls.own.facility.params;
//
//import static cn.sunline.common.constant.Constants.ORG;
//
//import cn.sunline.cls.own.facility.tool.GenSQL;
//import cn.sunline.cls.param.def.BlockCode;
//import cn.sunline.common.enums.Indicator;
//
///**
// * 锁定码
// *  初始化脚本占位101~120
// *
// * @author pengjingbei
// */
//public class GenBlockCode {
//
//	public static void main(String[] args) {
//		genSQL(101,	"0",	"未拖欠",			50, Indicator.N, Indicator.Y, Indicator.Y, Indicator.N, Indicator.Y);
//		genSQL(102,	"1",	"拖欠1-30天",		50, Indicator.N, Indicator.Y, Indicator.Y, Indicator.N, Indicator.Y);
//		genSQL(103,	"2",	"拖欠31-60天",		50, Indicator.N, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(104,	"3",	"拖欠61-90天",		50, Indicator.N, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(105,	"4",	"拖欠91-120天",		50, Indicator.Y, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(106,	"5",	"拖欠121-150天",		50, Indicator.Y, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(107,	"6",	"拖欠151-180天",		50, Indicator.Y, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(108,	"7",	"拖欠181-210天",		50, Indicator.Y, Indicator.N, Indicator.Y, Indicator.Y, Indicator.Y);
//		genSQL(109,	"8",	"拖欠211-240天",		50, Indicator.Y, Indicator.N, Indicator.N, Indicator.Y, Indicator.N);
//		genSQL(110,	"9",	"拖欠241天以上",		50, Indicator.Y, Indicator.N, Indicator.N, Indicator.Y, Indicator.N);
//		genSQL(111,	"T",	"贷款终止",			10, Indicator.Y, Indicator.N, Indicator.N, Indicator.Y, Indicator.N);
//		genSQL(111,	"W",	"贷款核销",			11, Indicator.Y, Indicator.N, Indicator.N, Indicator.Y, Indicator.N);
//	}
//
//
//	private static void genSQL(Integer id, String blockCode, String description, int priority, Indicator isTerminal, Indicator isWithdraw, Indicator isAcru, Indicator isCollection, Indicator stmtInd){
//		BlockCode b = new BlockCode();
//
//		b.blockCode = blockCode;
//		b.description = description;
//		b.priority = priority;
//		b.isWithdraw = isWithdraw;
//		b.isTerminal = isTerminal;
//		/******************** 累计利息  ********************/
//		b.isInterestAcru = isAcru;
//		b.isPenatlyAcru = isAcru;
//		b.isPenatlyPurposeAcru = isAcru;
//		b.isCompoundAcru = isAcru;
//		/******************** 免除  ********************/
//		b.isInterestWaive = Indicator.N;
//		b.isPenaltyWaive = Indicator.N;
//		b.isPenaltyPurposeWaive = Indicator.N;
//		b.isCompoundWaive = Indicator.N;
//		b.isServiceFeeWaive = Indicator.N;
//		b.isMulctFeeWaive = Indicator.N;
//		b.isLateFeeWaive = Indicator.N;
//
//		b.isCollection = isCollection;
//		b.stmtInd = stmtInd;
//
//		GenSQL.printInsertSQL(id, ORG, blockCode, description, b);
//	}
//}
