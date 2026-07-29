/** 
 * Project Name:cls-surface-api <br/>
 * File Name:EventResp.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.loanInq.protocol <br/> 
 * Date:2017年3月4日下午2:29:18 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;

/** 
 * <p>事件查询返回对象</p>
 * @version 1.0 2017年3月4日 Zcoup 修改内容:初版
 */

public class EventResp implements Serializable{
    
    private static final long serialVersionUID = 6548836311319863209L;

    private ClsLoanEvent clsLoanEvent;
    
    public ClsLoanEvent getClsLoanEvent() {
        return clsLoanEvent;
    }
    
    public void setClsLoanEvent(ClsLoanEvent clsLoanEvent) {
        this.clsLoanEvent = clsLoanEvent;
    }
    
}
