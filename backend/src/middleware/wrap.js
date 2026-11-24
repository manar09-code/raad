// Wraps an async route so that any error it throws is passed to the error handler
// at the bottom of server.js. Without it, an error in an async route would crash
// the request without answering. Usage: router.get('/', wrap(async (req, res) => { ... }))
module.exports = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);
