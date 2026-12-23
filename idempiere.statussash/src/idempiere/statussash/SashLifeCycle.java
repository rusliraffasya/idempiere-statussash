package idempiere.statussash;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.ShadowElement;
import org.zkoss.zk.ui.util.UiLifeCycle;

/** Setiap komponen baru di-attach: cari tab window (IADTabpanel) dan pasang pita. */
public class SashLifeCycle implements UiLifeCycle {

	private static final Logger log = Logger.getLogger(SashLifeCycle.class.getName());

	@Override
	public void afterComponentAttached(Component comp, Page page) {
		try {
			SashManager.scan(comp, 0);
		} catch (Throwable t) {
			log.log(Level.FINE, "Ribbon scan gagal", t);
		}
	}

	@Override public void afterComponentDetached(Component comp, Page prevpage) {}
	@Override public void afterComponentMoved(Component parent, Component child, Component prevparent) {}
	@Override public void afterPageAttached(Page page, Desktop desktop) {}
	@Override public void afterPageDetached(Page page, Desktop prevdesktop) {}
	@Override public void afterShadowAttached(ShadowElement shadow, Component host) {}
	@Override public void afterShadowDetached(ShadowElement shadow, Component prevhost) {}
}
