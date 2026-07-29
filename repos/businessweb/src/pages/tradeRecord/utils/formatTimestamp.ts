// 将时间戳转化为"YYYYMMDD" 或 "YYYYMMDD HH:MM" 格式的日期

export function formatTimestamp(timestamp: number, includeTime = true) {
  const date = new Date(timestamp);

  // 获取年、月、日
  const year = date.getFullYear();
  const month = padZero(date.getMonth() + 1); // 月份从0开始，需要加1
  const day = padZero(date.getDate());

  // 拼接日期部分
  let formattedDate = `${year}${month}${day}`;

  // 如果用户选择包含时间部分
  if (includeTime) {
    // 获取时、分
    const hours = padZero(date.getHours());
    const minutes = padZero(date.getMinutes());

    // 拼接时间部分
    formattedDate += ` ${hours}:${minutes}`;
  }

  return formattedDate;
}

// 补零函数，用于确保单个数字有两位
function padZero(num: number) {
  return num < 10 ? `0${num}` : num;
}
