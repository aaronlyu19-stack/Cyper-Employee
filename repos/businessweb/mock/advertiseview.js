import DOUBLE_COLUMN from './json/advertiseview/component/DOUBLE_COLUMN.json';

export default {
  '/apimock/advertiseview/component/data': async (req, res) => {
    res.json(DOUBLE_COLUMN);
  },
};
