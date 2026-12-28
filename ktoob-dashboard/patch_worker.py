#!/usr/bin/env python3
"""Adds the wide card-image field to the ktoob dashboard, inside the worker script.

Usage:  python3 patch_worker.py worker.js worker.patched.js

The dashboard HTML lives inside the worker script as a template literal, so the
inserted code uses no backticks and no ${...} on purpose: everything is plain
strings and concatenation, and the script source stays valid.
"""
import sys

FIELD = '''      <div class="field">
        <label>صورة الكارت الكبير (١٠٨٠×٦٤٧ — اختياري)</label>
        <div class="cover-pick">
          <div class="cover-preview" id="f-card-preview"></div>
          <div class="cover-actions">
            <div class="cover-btns">
              <button class="btn sm" id="f-card-btn">رفع صورة الكارت</button>
              <button class="btn sm ghost" id="f-card-del">شيله</button>
            </div>
            <div class="hint">صورة أفقية تظهر في الكروت اللي فوق بس. لو مرفعتهاش، التطبيق يستخدم غلاف الكتاب. الحد الأقصى ١٠ ميجا.</div>
            <div class="err" id="f-card-err" style="min-height:0"></div>
            <div class="progress hidden" id="f-card-prog"><i></i></div>
          </div>
        </div>
      </div>
'''

HANDLERS = '''  $("f-card-btn").addEventListener("click", () => pickCardImage());
  const cardDel = $("f-card-del");
  if (cardDel) cardDel.addEventListener("click", () => { draft.cardImage = null; renderEditor(); });
  const cardPrev = $("f-card-preview");
  if (cardPrev) cardPrev.innerHTML = draft.cardImage
    ? '<img src="' + esc(draft.cardImage) + '" alt="">'
    : "<small>مفيش صورة كارت<br>التطبيق هيستخدم غلاف الكتاب</small>";
'''

FUNC = '''async function pickCardImage() {
  const f = await pickFile("image/*");
  if (!f) return;
  if (f.size > MAX_COVER_MB * 1024 * 1024) return toast("صورة الكارت أكبر من " + MAX_COVER_MB + " ميجا — صغّرها الأول");
  const prog = $("f-card-prog");
  if (prog) prog.classList.remove("hidden");
  const bar = prog ? prog.firstElementChild : null;
  const errBox = $("f-card-err");
  if (errBox) errBox.textContent = "";
  try {
    const res = await uploadToCloudinary(f, "cover", (p) => { if (bar) bar.style.width = Math.round(p * 100) + "%"; });
    const wide = cardImageTransform(res.secure_url);
    draft.cardImage = wide;
    renderEditor();
    toast("صورة الكارت اترفعت");
  } catch (e) {
    if (errBox) errBox.textContent = "الرفع فشل: " + (e && e.message ? e.message : "جرب تاني");
    toast("الرفع فشل — جرب تاني");
  } finally {
    if (prog) prog.classList.add("hidden");
  }
}

function cardImageTransform(url) {
  if (!url) return url;
  return url.replace("/upload/", "/upload/c_fill,w_1080,h_647,q_auto,f_auto/");
}

'''

# 1) the field itself, right before the "featured" checkbox block
A_FIELD = '      <div class="field" style="margin-bottom:0">\n        <label style="display:flex;align-items:center;gap:8px">'
# 2) the click handlers, right after the cover ones
A_HANDLERS = '''  $("f-cover-btn").addEventListener("click", () => pickCover());
  const del = $("f-cover-del");
  if (del) del.addEventListener("click", () => { draft.cover = null; renderEditor(); });
'''
# 3) the upload function, right before renderSections
A_FUNC = 'function renderSections() {'
# 4) the stale checkbox wording
A_LABEL = 'كتاب مميز (يظهر في «ملخص الأسبوع»)'
N_LABEL = 'كتاب مميز (يظهر في كروت الرئيسية)'


def main(src, dst):
    s = open(src, encoding='utf-8').read()
    checks = [
        ('field', A_FIELD, 1),
        ('handlers', A_HANDLERS, 1),
        ('function', A_FUNC, 1),
        ('label', A_LABEL, 1),
    ]
    for name, anchor, want in checks:
        got = s.count(anchor)
        print('anchor %-9s found %d (need %d)' % (name, got, want))
        if got != want:
            raise SystemExit('anchor %s does not match exactly once — stop' % name)
    if 'f-card-btn' in s:
        raise SystemExit('the patch looks applied already — stop')

    s = s.replace(A_FIELD, FIELD + A_FIELD, 1)
    s = s.replace(A_HANDLERS, A_HANDLERS + HANDLERS, 1)
    s = s.replace(A_FUNC, FUNC + A_FUNC, 1)
    s = s.replace(A_LABEL, N_LABEL, 1)
    open(dst, 'w', encoding='utf-8').write(s)
    print('written', dst, len(s), 'bytes')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
