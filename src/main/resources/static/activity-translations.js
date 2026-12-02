// English translations of existing examples. Exact source matching avoids stale translations after edits.
(() => {
  const clubs = {
    '吉他社':'Guitar Club', 'ACM 协会':'ACM Association', '篮球社':'Basketball Club', '舞蹈社':'Dance Club',
    '【演示】漫画协会':'[Demo] Comics Association', '【演示】陶艺社':'[Demo] Pottery Club',
    '【演示】摄影协会':'[Demo] Photography Association', '【演示】汉服社':'[Demo] Hanfu Club',
    '【演示】茶文化协会':'[Demo] Tea Culture Association', '【演示】ACM协会':'[Demo] ACM Association',
    '【演示】篮球协会':'[Demo] Basketball Association', '【演示】乒乓球协会':'[Demo] Table Tennis Association'
  };
  const titles = {
    '草坪上的吉他交流会':'Guitar Meetup on the Lawn', '英语角':'English Corner',
    '吉他社团建':'Guitar Club Social', 'ACM新社员欢迎会':'ACM New Members Welcome'
  };
  const descriptions = {
    '带上喜欢的歌曲，和社员一起交流弹奏。欢迎零基础同学参加。':'Bring your favourite songs and share music with club members. Beginners are welcome.',
    '积极鼓励学生锻炼英语口语以及应用，本次活动邀请了本校留学生，同时也是一个很好的增长见识的机会\n本次活动开展时间为2026年11月1日下午3点到5点，请大家合理安排时间，欢迎积极报名参加~':'Practise your spoken English with international students from our university and broaden your horizons. The activity takes place on 1 November 2026 from 3 to 5 pm. Please plan your time and register to join.',
    '为了促进社团成员们积极融入，于12月1日下午5点40在西部操场进行社团交流活动，大家可以积极参加':'A club social at the West Sports Ground at 5:40 pm on 1 December to help members get to know one another. All members are welcome.',
    '为对于新同学参加本社团欢迎活动，欢迎所有新老社员参加！\n活动地点为学生活动中心图书馆一楼本周五下午3点':'A welcome event for new ACM members. New and existing members are welcome. The event is at 3 pm this Friday on the first floor of the Student Activity Centre Library.'
  };
  const categories = {
    '音乐':'Music', '运动':'Sports', '学术':'Academic', '艺术':'Arts', '公益':'Volunteering', '其他':'Other',
    '体育运动':'Sports', '艺术与设计':'Art and Design', '科技与编程':'Technology and Programming',
    '摄影与影像':'Photography and Film', '文学与文化':'Literature and Culture', '音乐与演奏':'Music and Performance',
    '公益志愿':'Volunteering', '户外与旅行':'Outdoor Activities and Travel', '语言交流':'Language Exchange', '职业发展':'Career Development'
  };
  const locations = {
    '学生活动中心':'Student Activity Centre',
    '犀浦校区 · 学生活动中心':'Xipu Campus · Student Activity Centre',
    '犀浦校区图书馆1号报告厅':'Xipu Campus Library · Lecture Hall 1',
    '西部操场':'West Sports Ground'
  };
  const requirements = {'不限':'Open to all','本校在读学生':'Current students','本校学生':'University students','ACM社团成员':'ACM club members'};
  const posts = { '虚构的公告内容':'Fictional announcement content for the course demonstration.' };
  for (let i = 1; i <= 6; i++) posts[`【演示】示例社团公告${i}`] = `[Demo] Club Announcement ${i}`;
  const clubApplications = {
    '示例社团申请':'Example club application',
    '示例：用于展示社团申请状态':'Example: demonstrating club application statuses',
    '为舞蹈爱好者聚集地！欢迎各位成为社团的一员！':'A meeting place for dance lovers. Everyone is welcome to join!'
  };
  for (let i = 1; i <= 4; i++) clubApplications[`【演示】示例申请社团${i}`] = `[Demo] Sample Club Application ${i}`;
  const groups = ['Comics Association','Pottery Club','Photography Association','Hanfu Club','Tea Culture Association','ACM Association','Basketball Association','Table Tennis Association'];
  const chinese = ['漫画协会','陶艺社','摄影协会','汉服社','茶文化协会','ACM协会','篮球协会','乒乓球协会'];
  for (let i = 0; i < 24; i++) {
    const group = i % 8, num = Math.floor(i / 8) + 1;
    titles[`【演示】${chinese[group]}交流活动${num}`] = `[Demo] ${groups[group]} Meetup ${num}`;
    descriptions[`课程展示用的虚构活动${String(i + 1).padStart(2, '0')}`] = `Fictional activity ${String(i + 1).padStart(2, '0')} for the course demonstration.`;
  }
  const translations = {club: clubs, title: titles, description: descriptions, category: categories, location: locations, requirements, post: posts, application: clubApplications};
  window.activityTranslation = (type, value) => {
    const direct = translations[type]?.[value];
    if (direct) return direct;
    return '';
  };
})();
