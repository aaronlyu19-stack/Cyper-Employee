import maininfo from './json/commonbff/common/customer/maininfo.json';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  '/apimock/commonbff/common/customer/maininfo': async (req, res) => {
    await delay(1000);
    res.json(maininfo);
  },
};
