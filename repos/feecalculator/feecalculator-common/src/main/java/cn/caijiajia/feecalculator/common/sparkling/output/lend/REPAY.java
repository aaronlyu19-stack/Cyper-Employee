/**
  * Copyright 2021 bejson.com 
  */
package cn.caijiajia.feecalculator.common.sparkling.output.lend;
import java.util.List;

/**
 * Auto-generated: 2021-06-02 14:50:10
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class REPAY {

    private List<String> orderInfo;
    private List<String> deduct;
    private Ext ext;
    public void setOrderInfo(List<String> orderInfo) {
         this.orderInfo = orderInfo;
     }
     public List<String> getOrderInfo() {
         return orderInfo;
     }

    public void setDeduct(List<String> deduct) {
         this.deduct = deduct;
     }
     public List<String> getDeduct() {
         return deduct;
     }

    public void setExt(Ext ext) {
         this.ext = ext;
     }
     public Ext getExt() {
         return ext;
     }

}