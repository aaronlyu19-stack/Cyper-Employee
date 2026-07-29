import faceStrategyConfig from './json/faceDetect/faceDetectStrategy_H5.json';
import faceToken from './json/faceDetect/token.json';
import facePrecheck from './userauth/authenticate/face/precheckv2/1.json';
import facePrecheckErr from './userauth/authenticate/face/precheckv2/2.json';

const delay = (ms) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

export default {
  '/apimock/userauth/authenticate/face/precheckv2/undefined': async (
    req,
    res,
  ) => {
    await delay(1000);
    res.json(facePrecheckErr || faceStrategyConfig || facePrecheck);
  },

  'POST /apimock/userauth/face/token': async (req, res) => {
    res.json(faceToken);
  },

  '/userauth/authenticate/face/precheckv2/undefined': async (req, res) => {
    await delay(1000);
    res.status(422);
    res.json(facePrecheckErr || faceStrategyConfig || facePrecheck);
  },
};
