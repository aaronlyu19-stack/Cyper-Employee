package cn.caijiajia.loancore.function.util;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DataHolder<T> {
  private T data;

  public DataHolder(T data){
    this.data = data;
  }
}
