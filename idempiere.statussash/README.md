# StatusSash for iDempiere

**See every document's status at a glance.**
StatusSash adds a stitched diagonal sash to the corner of every iDempiere window tab that
shows the current record's **DocStatus**: Drafted, In Progress, Completed, Closed, Voided, and more.

![StatusSash preview](docs/statussash-preview.png)

*Illustration of the sash design. Replace it with a screenshot from your own iDempiere before you publish.*

## Features
- **Works everywhere.** Any window or tab that has a `DocStatus` column gets a sash. That includes
  Orders, Invoices, Payments, Shipments, Journals, Requisitions, and your own custom tables.
- **Live.** The sash updates when you move between records or run Complete, Void, Close, or Reverse.
- **Multi-language.** The sash text comes from the DocStatus reference list in the user's login language.
- **"Inactive" sash** for records with `IsActive = N` on windows that have no DocStatus.
- **Zero layout impact.** The sash floats over the form, ignores clicks, and never moves a field.
- **No dictionary changes.** It adds no tables, columns, or forms. Install the JAR and it works.
- **Configurable** from the System Configurator: colours, position, opacity, and stitching.

## Installation
1. Open the Felix Web Console: `http://<server>:8080/osgi/system/console/bundles`
2. Click **Install/Update…**, tick **Start Bundle**, choose `idempiere.statussash_1.0.1.jar`, then click **Install or Update**.
3. Check that the bundle is **Active**, then log in again or press Ctrl+F5 in the browser.

To uninstall, stop or uninstall the bundle `idempiere.statussash` in the Felix console.

## Configuration (optional)
Use **System Admin > General Rules > System Rules > System Configurator** (client System).
StatusSash uses the defaults below when no record exists.

| Name | Default | Description |
|---|---|---|
| STATUSSASH_ENABLED | Y | `N` turns the sash off |
| STATUSSASH_POSITION | right | `left` puts the sash in the top-left corner |
| STATUSSASH_INACTIVE | Y | Show an "Inactive" sash for inactive records |
| STATUSSASH_STITCH | Y | Stitched edges on the sash |
| STATUSSASH_STITCH_COLOR | rgba(255,255,255,.75) | Stitch colour |
| STATUSSASH_OPACITY | 0.92 | Sash opacity (0.1 – 1) |
| STATUSSASH_TEXT_COLOR | #ffffff | Text colour |
| STATUSSASH_COLOR_DR | #6a6d70 | Drafted |
| STATUSSASH_COLOR_IP | #e76500 | In Progress |
| STATUSSASH_COLOR_CO | #107c41 | Completed |
| STATUSSASH_COLOR_CL | #354a5f | Closed |
| STATUSSASH_COLOR_VO | #c43e1c | Voided |
| STATUSSASH_COLOR_RE | #c43e1c | Reversed |
| STATUSSASH_COLOR_NA | #c43e1c | Not Approved |
| STATUSSASH_COLOR_AP | #038387 | Approved |
| STATUSSASH_COLOR_WC | #7719aa | Waiting Confirmation |
| STATUSSASH_COLOR_WP | #7719aa | Waiting Payment |
| STATUSSASH_COLOR_IN | #b8860b | Invalid |
| STATUSSASH_COLOR_UNKNOWN | #6a6d70 | Unknown (`??`), custom status codes and any other value |
| STATUSSASH_COLOR_INACTIVE | #354a5f | Inactive record |

Changes apply on the next record navigation. Run **Cache Reset** or log in again if a value does not take effect.

## How it works
StatusSash registers a ZK `UiLifeCycle` listener. When a window tab (`IADTabpanel`) appears, it
subscribes to the tab's `GridTab` data status events and draws a plain DOM element in the tab's
corner. The sash is not a ZK component, so it does not affect ZK layout or flex calculations.

## Compatibility
- Designed for iDempiere **8.2 up to 13** (Java 11 bytecode, so it runs on Java 11, 17 and 21).
- It uses only long-standing, stable APIs: ZK `UiLifeCycle`, `IADTabpanel.getGridTab()`,
  `GridTab` data status events, `MRefList` and `MSysConfig`.
- Tested on: iDempiere 11.

## Build from source
Import the project into your iDempiere Eclipse workspace (File > Import > Existing Projects),
then use Export > Deployable plug-ins and fragments.
Dependencies: `org.adempiere.base`, `org.adempiere.ui.zk`, and the ZK packages.

## Changelog

- **1.0.1**: Unknown (`??`) and custom status codes now use the `STATUSSASH_COLOR_UNKNOWN` color. Before, they showed a sash without a background color.
- **1.0.0**: First release.

## License
GPL-2.0, the same license as iDempiere. See `LICENSE`.

## Contributing
Issues and pull requests are welcome. Ideas for future versions: per-document-type colours,
a sash in grid view rows, and an optional date/user line on the sash.
