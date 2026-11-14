// Translations: French, English and Tunisian Arabic (right-to-left)
const DICT = { fr: {}, en: {}, ar: {} };
let LANG = localStorage.getItem('raad_lang') || 'fr';

// Each page can add its own texts with addTranslations({ fr: {...}, en: {...}, ar: {...} })
function addTranslations(obj) {
  Object.keys(obj).forEach((lang) => Object.assign(DICT[lang], obj[lang]));
}

function t(key) {
  return (DICT[LANG] && DICT[LANG][key]) || DICT.fr[key] || key;
}

// Translates every element marked with data-i18n or data-i18n-placeholder
function applyLang() {
  document.documentElement.lang = LANG;
  document.documentElement.dir = LANG === 'ar' ? 'rtl' : 'ltr';
  document.querySelectorAll('[data-i18n]').forEach((el) => { el.textContent = t(el.dataset.i18n); });
  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => { el.placeholder = t(el.dataset.i18nPlaceholder); });
  document.querySelectorAll('.lang-switch button').forEach((b) => b.classList.toggle('active', b.dataset.lang === LANG));
  if (typeof onLangChange === 'function') onLangChange();
}

function setLang(lang) {
  LANG = lang;
  localStorage.setItem('raad_lang', lang);
  applyLang();
}

addTranslations({
  fr: {
    'common.logout': 'Déconnexion',
    'login.tagline': 'Livraison de repas en Tunisie',
    'login.email': 'E-mail',
    'login.password': 'Mot de passe',
    'login.submit': 'Se connecter',
    'login.error': 'E-mail ou mot de passe incorrect',
    'login.wrongRole': 'Ce compte ne peut pas utiliser l’application web.',
  },
  en: {
    'common.logout': 'Log out',
    'login.tagline': 'Meal delivery in Tunisia',
    'login.email': 'E-mail',
    'login.password': 'Password',
    'login.submit': 'Log in',
    'login.error': 'Wrong email or password',
    'login.wrongRole': 'This account cannot use the web app.',
  },
  ar: {
    'common.logout': 'اخرج',
    'login.tagline': 'تسليم الماكلة في تونس',
    'login.email': 'الإيميل',
    'login.password': 'كلمة السر',
    'login.submit': 'ادخل',
    'login.error': 'الإيميل ولا كلمة السر غالطين',
    'login.wrongRole': 'هذا الحساب ما ينجمش يستعمل تطبيق الويب',
  },
});
