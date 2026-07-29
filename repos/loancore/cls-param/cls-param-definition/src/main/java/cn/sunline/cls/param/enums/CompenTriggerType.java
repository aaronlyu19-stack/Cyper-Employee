package cn.sunline.cls.param.enums;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 代偿触发条件
 * 
 * @author mengfs
 */
@EnumInfo({
	"TD|按期供逾期天数代偿",
    "TA|按期供账龄代偿",
    "LD|按借据逾期天数代偿",
    "LA|按借据账龄代偿",
    "LC|按期供代偿次数代偿"
})
public enum CompenTriggerType {

	/**
	 * 按期供逾期天数代偿-TermCompenOverDueDays
	 */
	TD(CompenTriggerType.T,CompenReason.D),
	/**
	 * 按期供账龄代偿-TermCompenAgeCode
	 */
	TA(CompenTriggerType.T,CompenReason.A),
	/**
	 * 按借据逾期天数代偿-LoanCompenOverDueDays
	 */
	LD(CompenTriggerType.L,CompenReason.D),
    /**
     * 按借据账龄代偿-LoanCompenAgeCode
     */
	LA(CompenTriggerType.L,CompenReason.A),
    /**
     * 按期供代偿次数代偿-LoanCompenNbr
     */
	LC(CompenTriggerType.L,CompenReason.C);

    public final static String L ="L";
    public final static String T ="T";

    CompenTriggerType(String group,CompenReason reason){this.group =group;this.reason=reason;}

    private String group;
    private CompenReason reason;

    public String getGroup() {
        return group;
    }
	public CompenReason getReason() {
		return reason;
	}

    public boolean compareTo(Object obj1, Object obj2){
        if(obj1 instanceof Integer && obj2 instanceof Integer) {
            return ((Integer) obj1)>=((Integer) obj2);
        }else if(obj1 instanceof String && obj2 instanceof String){
            return ((String) obj1).compareTo((String) obj2)>=0;
        }else{
//            RespCode.E_000.exception("参数类型错误");
            return false;
        }
    }

    public static List<CompenTriggerType> getCompen(String group, Set<CompenTriggerType> defKeys){
        List<CompenTriggerType> defList = new ArrayList<>();
        for(CompenTriggerType def:defKeys){
            if(def.getGroup().equals(group)) defList.add(def);
        }
        return defList;
    }

    public static List<CompenTriggerType> getloanCompen(Set<CompenTriggerType> defKeys){
        return getCompen(CompenTriggerType.L,defKeys);
    }

    public static List<CompenTriggerType> getTermCompen(Set<CompenTriggerType> defKeys){
        return getCompen(CompenTriggerType.T,defKeys);
    }
}
