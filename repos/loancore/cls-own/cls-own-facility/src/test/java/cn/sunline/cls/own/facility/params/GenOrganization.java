//package cn.sunline.cls.own.facility.params;
//
//import static cn.sunline.common.constant.Constants.ORG;
//
//import cn.sunline.cls.own.facility.tool.GenSQL;
//import cn.sunline.cls.param.def.Organization;
//
///**
// * 机构级参数
// *
// * @author pengjingbei
// */
//public class GenOrganization {
//
//	public static void main(String[] args) {
//		Organization o = new Organization();
//
//		o.organizationName = "本机构";
//		o.description = "本机构";
//		o.hotLine = "010-88888888";
//		o.address = "宇宙中心";
//		o.baseCurrency = "156";
//		o.bankAcctName = "宇宙";
//		o.bankAcctNo = "6225 8888 8888 8888";
//		o.bankName = "宇宙银行";
//		o.bankCode = "8888";
////		o.postDateType = PostDateType.P;
//		o.glLevel = "1";
//
//		GenSQL.printInsertSQL(999000000, ORG, "*", o.organizationName, o);
//	}
//}