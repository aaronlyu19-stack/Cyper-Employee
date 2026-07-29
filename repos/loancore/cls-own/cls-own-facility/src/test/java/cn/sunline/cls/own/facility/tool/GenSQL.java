//package cn.sunline.cls.own.facility.tool;
//
//import com.thoughtworks.xstream.XStream;
//import com.thoughtworks.xstream.io.xml.DomDriver;
//import com.thoughtworks.xstream.mapper.MapperWrapper;
//
//public class GenSQL {
//	private static final String GLOBAL_KEY = "*";
//
//	private static final String NEW_LINE = "\r\n";
//
//	/**
//	 * 打印插入SQL
//	 *
//	 * @param org
//	 * @param key
//	 * @param param
//	 */
//	public static void printInsertSQL(Integer id, String org, String key, String name, Object param){
//		if (key == null)
//			key = GLOBAL_KEY;
//
//		StringBuffer sb = new StringBuffer("DELETE FROM TM_PRM_OBJECT").append(NEW_LINE);
//		sb.append(" WHERE ORG = ").append("'").append(org).append("'");
//		sb.append(" AND ").append("PARAM_CLASS").append("=").append("'").append(param.getClass().getCanonicalName()).append("'");
//		if (!key.equals(GLOBAL_KEY)) {
//			sb.append(" AND ").append("PARAM_KEY").append("=").append("'").append(key).append("'");
//		}
//		sb.append(";").append(NEW_LINE);
//
//		System.out.println(sb.toString());
//
//		System.out.println("INSERT INTO TM_PRM_OBJECT(ID, ORG, PARAM_CLASS, PARAM_KEY, PARAM_NAME, PARAM_OBJECT, MTN_TIMESTAMP, MTN_USER, JPA_VERSION)");
//		System.out.println("VALUES("+id+", '" +org+ "','" +param.getClass().getCanonicalName()+ "','" +key+ "','" +name+ "','" +encode(param)+ "'," +null+ "," +"'admin'"+ "," +0+ ");");
//		System.out.println();
//	}
//
//	private static String encode(Object obj){
//		xstream.setMode(XStream.NO_REFERENCES);
//		return xstream.toXML(obj);
//	}
//
//	/**
//	 * xstream对象. xstream是线程安全的
//	 */
//	private static XStream xstream = new XStream(new DomDriver()){
//		//目的是为了忽略不存在的字段，这种情况在参数结构变动经常发生
//		protected MapperWrapper wrapMapper(MapperWrapper next) {
//			return new MapperWrapper(next) {
//
//				public boolean shouldSerializeMember(@SuppressWarnings("rawtypes") Class definedIn, String fieldName) {
//					return definedIn != Object.class ? super.shouldSerializeMember(definedIn, fieldName) : false;
//				}
//
//			};
//		}
//	};
//
//}
