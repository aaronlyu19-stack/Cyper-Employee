export const checkDefaultRepayTool = (list) => {
  const isHasGroupFlag = list
    ?.filter((itm) => itm?.type !== 'overpayment')
    ?.filter((itm) => {
      return itm?.groupFlag;
    })?.length;
  if (isHasGroupFlag) {
    return list;
  } else {
    const debitWay = list?.find((itm) => itm?.type === 'debit');
    if (debitWay) {
      return [
        {
          ...debitWay,
          groupFlag: 'Recommend_Set', // 默认为推荐方式
        },
      ];
    } else {
      return list
        ?.filter((itm) => itm?.type !== 'overpayment')
        ?.map((itm) => {
          return {
            ...itm,
            groupFlag: 'Other_Set',
          };
        });
    }
  }
};
