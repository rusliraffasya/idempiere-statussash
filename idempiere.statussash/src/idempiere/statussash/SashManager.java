package idempiere.statussash;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.adempiere.webui.adwindow.IADTabpanel;
import org.compiere.model.DataStatusEvent;
import org.compiere.model.DataStatusListener;
import org.compiere.model.GridTab;
import org.compiere.model.MRefList;
import org.compiere.model.MSysConfig;
import org.compiere.util.Env;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.util.Clients;

/**
 * StatusSash: diagonal DocStatus sash on the corner of every window tab.
 * Mendengarkan perpindahan record (DataStatusEvent) lalu memperbarui elemen DOM
 * (bukan komponen ZK, jadi tidak mempengaruhi perhitungan layout/flex).
 */
public final class SashManager {

	private static final Logger log = Logger.getLogger(SashManager.class.getName());
	private static final int AD_REFERENCE_DOCSTATUS = 131;
	private static final Set<GridTab> watched = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

	private SashManager() {}

	/** Cari IADTabpanel di bawah komponen yang baru di-attach. */
	static void scan(Component comp, int depth) {
		if (comp == null || depth > 14) return;
		String cn = comp.getClass().getName();
		if (comp instanceof IADTabpanel) {
			watch((IADTabpanel) comp);
		} else if (!cn.startsWith("org.adempiere.webui") && !cn.startsWith("org.zkoss.zul.Tab")
				&& !cn.startsWith("org.zkoss.zul.Div") && !cn.startsWith("org.zkoss.zul.Vlayout")
				&& !cn.startsWith("org.zkoss.zul.Borderlayout") && !cn.startsWith("org.zkoss.zul.Center")
				&& !cn.startsWith("org.zkoss.zul.Hlayout")) {
			return;
		}
		List<Component> children = comp.getChildren();
		if (children == null) return;
		Object[] arr = children.toArray();
		for (Object c : arr) scan((Component) c, depth + 1);
	}

	private static void watch(IADTabpanel panel) {
		GridTab tab;
		try { tab = panel.getGridTab(); } catch (Throwable t) { return; }
		if (tab == null) return;
		boolean hasDocStatus = tab.getField("DocStatus") != null;
		boolean hasActive = tab.getField("IsActive") != null;
		if (!hasDocStatus && !hasActive) return;
		if (watched.add(tab)) {
			final java.lang.ref.WeakReference<IADTabpanel> ref = new java.lang.ref.WeakReference<>(panel);
			tab.addDataStatusListener(new DataStatusListener() {
				@Override
				public void dataStatusChanged(DataStatusEvent e) {
					IADTabpanel p = ref.get();
					if (p != null) update(p, tab);
				}
			});
		}
		update(panel, tab);
	}

	static void update(IADTabpanel panel, GridTab tab) {
		try {
			Execution exec = Executions.getCurrent();
			if (exec == null || panel.getDesktop() == null || exec.getDesktop() != panel.getDesktop()) return;

			String code = null, text = null;
			if (MSysConfig.getBooleanValue("STATUSSASH_ENABLED", true)) {
				Object ds = tab.getField("DocStatus") != null ? tab.getValue("DocStatus") : null;
				if (ds != null && !ds.toString().isEmpty()) {
					code = ds.toString();
					String name = null;
					try { name = MRefList.getListName(Env.getCtx(), AD_REFERENCE_DOCSTATUS, code); } catch (Throwable t) { /* ignore */ }
					text = (name == null || name.isEmpty()) ? code : name;
					if (!hasColor(code)) code = "unknown"; // ??, custom codes and anything else use the UNKNOWN color
				} else if (MSysConfig.getBooleanValue("STATUSSASH_INACTIVE", true) && tab.getField("IsActive") != null) {
					Object act = tab.getValue("IsActive");
					if (Boolean.FALSE.equals(act) || "N".equals(act)) {
						code = "inactive";
						text = "Inactive";
					}
				}
			}
			boolean left = "left".equalsIgnoreCase(MSysConfig.getValue("STATUSSASH_POSITION", "right"));
			Clients.evalJavaScript(js(panel.getUuid(), code, text, left, css()));
		} catch (Throwable t) {
			log.log(Level.FINE, "StatusSash update failed", t);
		}
	}

	private static final String[][] COLORS = {
		{"DR", "#6a6d70"}, {"IP", "#e76500"}, {"CO", "#107c41"}, {"CL", "#354a5f"},
		{"VO", "#c43e1c"}, {"RE", "#c43e1c"}, {"NA", "#c43e1c"}, {"AP", "#038387"},
		{"WC", "#7719aa"}, {"WP", "#7719aa"}, {"IN", "#b8860b"}, {"unknown", "#6a6d70"}, {"inactive", "#354a5f"}
	};

	/** True when the status code has its own color rule (DR, CO, ...). */
	static boolean hasColor(String code) {
		for (String[] c : COLORS) {
			if (c[0].equals(code) && !"unknown".equals(code) && !"inactive".equals(code)) return true;
		}
		return false;
	}

	/** CSS pita; warna bisa diganti lewat SysConfig STATUSSASH_COLOR_<KODE>. */
	static String css() {
		boolean stitch = MSysConfig.getBooleanValue("STATUSSASH_STITCH", true);
		String stitchColor = clean(MSysConfig.getValue("STATUSSASH_STITCH_COLOR", "rgba(255,255,255,.75)"));
		StringBuilder sb = new StringBuilder();
		sb.append(".ss-wrap{position:absolute;top:0;right:0;width:150px;height:150px;overflow:hidden;pointer-events:none;z-index:30;}")
		  .append(".ss-wrap.ss-left{right:auto;left:0;}")
		  .append(".ss-sash{position:absolute;top:34px;right:-50px;width:220px;transform:rotate(45deg);text-align:center;")
		  .append("font:bold 12px/30px 'Segoe UI',Arial,sans-serif;letter-spacing:.1em;text-transform:uppercase;color:")
		  .append(clean(MSysConfig.getValue("STATUSSASH_TEXT_COLOR", "#ffffff")))
		  .append(";white-space:nowrap;box-shadow:0 2px 6px rgba(0,0,0,.28);opacity:")
		  .append(clean(MSysConfig.getValue("STATUSSASH_OPACITY", "0.92")))
		  .append(";}")
		  .append(".ss-left .ss-sash{right:auto;left:-50px;transform:rotate(-45deg);}");
		if (stitch) {
			sb.append(".ss-sash::before,.ss-sash::after{content:'';position:absolute;left:0;right:0;border-top:1.5px dashed ")
			  .append(stitchColor).append(";}")
			  .append(".ss-sash::before{top:3px;}.ss-sash::after{bottom:3px;}");
		}
		for (String[] c : COLORS) {
			String key = "STATUSSASH_COLOR_" + c[0].toUpperCase();
			sb.append(".ss-sash.ss-").append(c[0]).append("{background-color:")
			  .append(clean(MSysConfig.getValue(key, c[1]))).append(";}");
		}
		return sb.toString();
	}

	private static String clean(String v) {
		return v == null ? "" : v.replaceAll("[^#a-zA-Z0-9(),.% -]", "");
	}

	private static String js(String uuid, String code, String text, boolean left, String css) {
		return "(function(id,c,t,l,n,s){var st=document.getElementById('statussash-css');"
			+ "if(!st){st=document.createElement('style');st.id='statussash-css';document.head.appendChild(st);}"
			+ "if(st.textContent!==s)st.textContent=s;"
			+ "function f(){var p=document.getElementById(id);"
			+ "if(!p){if(n-->0)setTimeout(f,150);return;}"
			+ "var r=null;for(var i=0;i<p.children.length;i++){if(p.children[i].className&&p.children[i].className.indexOf('ss-wrap')>=0){r=p.children[i];break;}}"
			+ "if(!t){if(r)r.parentNode.removeChild(r);return;}"
			+ "if(!r){r=document.createElement('div');r.appendChild(document.createElement('div'));p.appendChild(r);}"
			+ "if(window.getComputedStyle(p).position==='static')p.style.position='relative';"
			+ "r.className='ss-wrap'+(l?' ss-left':'');r.firstChild.className='ss-sash ss-'+c;r.firstChild.textContent=t;}"
			+ "setTimeout(f,0);})("
			+ q(uuid) + "," + q(code) + "," + q(text) + "," + left + ",10," + q(css) + ");";
	}

	private static String q(String s) {
		if (s == null) return "null";
		StringBuilder sb = new StringBuilder("\"");
		for (char ch : s.toCharArray()) {
			if (ch == '"' || ch == '\\') sb.append('\\').append(ch);
			else if (ch < 0x20 || ch == '<' || ch == '>' || ch == '&' || ch == '\'') sb.append(String.format("\\u%04x", (int) ch));
			else sb.append(ch);
		}
		return sb.append('"').toString();
	}
}
