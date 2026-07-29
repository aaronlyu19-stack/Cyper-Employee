package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;
import java.util.Map;

import cn.sunline.cls.param.def.loan.fee.MulctFeeDef;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.MulctFeeMethod;

public class MulctTableItem implements Serializable{
    
    private static final long serialVersionUID = -4781000559565601028L;

    private String mulctTableCd;

    private String mulctTableName;

    private String description;

    private MulctFeeMethod mulctFeeMethod;
    
    private BucketRadix mulctFeeRadix;

    private String mulctFeeDefMap;
    
    private Map<String, MulctFeeDef> realMulctFeeDefMap;

	public String getMulctTableCd() {
		return mulctTableCd;
	}

	public void setMulctTableCd(String mulctTableCd) {
		this.mulctTableCd = mulctTableCd;
	}

	public String getMulctTableName() {
		return mulctTableName;
	}

	public void setMulctTableName(String mulctTableName) {
		this.mulctTableName = mulctTableName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public MulctFeeMethod getMulctFeeMethod() {
		return mulctFeeMethod;
	}

	public void setMulctFeeMethod(MulctFeeMethod mulctFeeMethod) {
		this.mulctFeeMethod = mulctFeeMethod;
	}

	public BucketRadix getMulctFeeRadix() {
		return mulctFeeRadix;
	}

	public void setMulctFeeRadix(BucketRadix mulctFeeRadix) {
		this.mulctFeeRadix = mulctFeeRadix;
	}

    public String getMulctFeeDefMap() {
        return mulctFeeDefMap;
    }

    
    public void setMulctFeeDefMap(String mulctFeeDefMap) {
        this.mulctFeeDefMap = mulctFeeDefMap;
    }

    
    public Map<String, MulctFeeDef> getRealMulctFeeDefMap() {
        return realMulctFeeDefMap;
    }

    
    public void setRealMulctFeeDefMap(Map<String, MulctFeeDef> realMulctFeeDefMap) {
        this.realMulctFeeDefMap = realMulctFeeDefMap;
    }
    

//    @Override
//	public String toString() {
//		return "Mulct [mulctTableCd=" + mulctTableCd + ", mulctTableName=" + mulctTableName + ", description="
//				+ description + ", mulctFeeMethod=" + mulctFeeMethod + ", mulctFeeRadix=" + mulctFeeRadix
//				+ ", mulctFeeDefMap=" + mulctFeeDefMap + "]";
//	}
//
//	public Mulct(String mulctTableCd, String mulctTableName, String description, MulctFeeMethod mulctFeeMethod,
//			BucketRadix mulctFeeRadix, Map<String, MulctFeeDef> mulctFeeDefMap) {
//		super();
//		this.mulctTableCd = mulctTableCd;
//		this.mulctTableName = mulctTableName;
//		this.description = description;
//		this.mulctFeeMethod = mulctFeeMethod;
//		this.mulctFeeRadix = mulctFeeRadix;
//		this.mulctFeeDefMap = mulctFeeDefMap;
//	}
//
//	public Mulct() {
//		super();
//	}
}
