// i18n.js: translations (French, English, Tunisian Arabic) shared by every web page.
// A page marks its texts with data-i18n="some.key" in the HTML, and applyLang() fills them in.
// The mobile app does the same thing with its own language switch (Localized.kt).
// Translations: French, English and Tunisian Arabic (right-to-left)
// The dictionary: one object per language, filled by addTranslations()
const DICT = { fr: {}, en: {}, ar: {} };
// The chosen language is remembered by the browser; French is the default
let LANG = localStorage.getItem('raad_lang') || 'fr';

// Each page can add its own texts with addTranslations({ fr: {...}, en: {...}, ar: {...} })
// Merges the texts of a page into the dictionary
function addTranslations(obj) {
  Object.keys(obj).forEach((lang) => Object.assign(DICT[lang], obj[lang]));
}

// Returns the text for a key in the current language; falls back to French, then to the key itself so nothing is ever blank
function t(key) {
  return (DICT[LANG] && DICT[LANG][key]) || DICT.fr[key] || key;
}

// Translates every element marked with data-i18n or data-i18n-placeholder
function applyLang() {
  document.documentElement.lang = LANG;
  // Arabic is written right to left, so the whole page direction is flipped
  document.documentElement.dir = LANG === 'ar' ? 'rtl' : 'ltr';
  document.querySelectorAll('[data-i18n]').forEach((el) => { el.textContent = t(el.dataset.i18n); });
  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => { el.placeholder = t(el.dataset.i18nPlaceholder); });
  // Highlight the button of the current language
  document.querySelectorAll('.lang-switch button').forEach((b) => b.classList.toggle('active', b.dataset.lang === LANG));
  // Pages that draw content with JavaScript (restaurant.js, admin.js) define onLangChange() to redraw it in the new language
  if (typeof onLangChange === 'function') onLangChange();
}

// Called by the FR / EN / AR buttons
function setLang(lang) {
  LANG = lang;
  localStorage.setItem('raad_lang', lang);
  applyLang();
}

// Texts used by the login page and the common header (each dashboard adds its own in its own file)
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
