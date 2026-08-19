package com.yong.usefulgram.settings;

import android.os.Build;
import android.text.TextUtils;
import android.view.View;

import androidx.core.text.HtmlCompat;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;
import java.util.Locale;

import com.yong.usefulgram.UsefulConfig;
import com.yong.usefulgram.translator.Translator;
import com.yong.usefulgram.translator.TranslatorApps;
import com.yong.usefulgram.translator.deepl.DeepLOAuth;

public class UsefulGeneralSettingsActivity extends BaseUsefulSettingsActivity {

    private final int ipv6Row = rowId++;

    private final int showOriginalRow = rowId++;
    private final int translatorTypeRow = rowId++;
    private final int translatorExternalAppRow = rowId++;
    private final int deeplAuthRow = rowId++;
    private final int translationProviderRow = rowId++;
    private final int translationTargetRow = rowId++;
    private final int doNotTranslateRow = rowId++;
    private final int autoTranslateRow = rowId++;

    private final int hideNewsFromNavRow = rowId++;
    private final int hideForYouRow = rowId++;

    private final int accentAsNotificationColorRow = rowId++;
    private final int silenceNonContactsRow = rowId++;

    private final int nameOrderRow = rowId++;
    private final int idTypeRow = rowId++;

    private final int externalStreamingProtocolRow = rowId++;

    private final int disabledInstantCameraRow = rowId++;
    private final int askBeforeCallRow = rowId++;
    private final int openArchiveOnPullRow = rowId++;

    private CharSequence getTranslationProvider() {
        var providers = Translator.getProviders();
        var names = providers.first;
        var types = providers.second;
        if (names == null || types == null) {
            return "";
        }
        int index = types.indexOf(UsefulConfig.translationProvider);
        if (index < 0) {
            return "";
        } else {
            return names.get(index);
        }
    }

    private CharSequence getTranslationTarget() {
        var language = UsefulConfig.translationTarget;
        CharSequence value;
        if (language.equals("app")) {
            value = LocaleController.getString(R.string.TranslationTargetApp);
        } else {
            Locale locale = Locale.forLanguageTag(language);
            if (!TextUtils.isEmpty(locale.getScript())) {
                value = HtmlCompat.fromHtml(locale.getDisplayScript(), HtmlCompat.FROM_HTML_MODE_LEGACY);
            } else {
                value = locale.getDisplayName();
            }
        }
        return value;
    }

    private CharSequence getRestrictedLanguages() {
        var langCodes = Translator.getRestrictedLanguages();
        CharSequence value;
        if (langCodes.size() == 1) {
            Locale locale = Locale.forLanguageTag(langCodes.get(0));
            if (!TextUtils.isEmpty(locale.getScript())) {
                value = HtmlCompat.fromHtml(locale.getDisplayScript(), HtmlCompat.FROM_HTML_MODE_LEGACY);
            } else {
                value = locale.getDisplayName();
            }
        } else {
            value = LocaleController.formatPluralString("Languages", langCodes.size());
        }
        return value;
    }

    private CharSequence getTranslatorType() {
        return switch (UsefulConfig.transType) {
            case UsefulConfig.TRANS_TYPE_TG -> LocaleController.getString(R.string.TranslatorTypeTG);
            case UsefulConfig.TRANS_TYPE_EXTERNAL ->
                    LocaleController.getString(R.string.TranslatorTypeExternal);
            default -> LocaleController.getString(R.string.TranslatorTypeUseful);
        };
    }

    private CharSequence getTranslatorExternalApp() {
        var app = TranslatorApps.getTranslatorApp();
        return app == null ? "" : app.title;
    }

    private CharSequence getDeepLState() {
        var idInfo = DeepLOAuth.getIdInfo();
        if (idInfo == null) {
            return LocaleController.getString(R.string.BotAuthLogin);
        } else {
            var email = idInfo.email;
            var atIndex = email.indexOf('@');
            var localPart = email.substring(0, atIndex);
            var domainPart = email.substring(atIndex);
            var visiblePart = localPart.length() <= 3
                    ? localPart
                    : localPart.substring(0, 3);
            return visiblePart + "..." + domainPart;
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.Connection)));
        items.add(UItem.asCheck(ipv6Row, LocaleController.getString(R.string.PreferIPv6)).slug("ipv6").setChecked(UsefulConfig.preferIPv6));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(LocaleController.getString(R.string.Translator)));
        items.add(TextSettingsCellFactory.of(translatorTypeRow, LocaleController.getString(R.string.TranslatorType), getTranslatorType()).slug("translatorType"));
        if (UsefulConfig.transType != UsefulConfig.TRANS_TYPE_EXTERNAL) {
            if (UsefulConfig.transType == UsefulConfig.TRANS_TYPE_NEKO) {
                items.add(UItem.asCheck(showOriginalRow, LocaleController.getString(R.string.TranslatorShowOriginal)).slug("showOriginalRow").setChecked(UsefulConfig.showOriginal));
            }
            items.add(TextSettingsCellFactory.of(translationProviderRow, LocaleController.getString(R.string.TranslationProviderShort), getTranslationProvider()).slug("translationProvider"));
            if (Translator.PROVIDER_DEEPL.equals(UsefulConfig.translationProvider)) {
                items.add(TextSettingsCellFactory.of(deeplAuthRow, LocaleController.getString(R.string.ProviderDeepLTranslate), getDeepLState()).slug("deeplAUth"));
            }
            items.add(TextSettingsCellFactory.of(translationTargetRow, LocaleController.getString(R.string.TranslationTarget), getTranslationTarget()).slug("translationTarget"));
            items.add(TextSettingsCellFactory.of(doNotTranslateRow, LocaleController.getString(R.string.DoNotTranslate), getRestrictedLanguages()).slug("doNotTranslate"));
            items.add(UItem.asCheck(autoTranslateRow, LocaleController.getString(R.string.AutoTranslate), LocaleController.getString(R.string.AutoTranslateAbout)).slug("autoTranslate").setChecked(UsefulConfig.autoTranslate));
        } else {
            items.add(TextSettingsCellFactory.of(translatorExternalAppRow, LocaleController.getString(R.string.TranslationProviderShort), getTranslatorExternalApp()).slug("translatorExternalApp"));
        }
        items.add(UItem.asShadow(LocaleController.getString(R.string.TranslateMessagesInfo1)));

        if (getMessagesController().newsFeedAllowed()) {
            items.add(UItem.asHeader(LocaleController.getString(R.string.NewsTitle)));
            items.add(UItem.asCheck(hideNewsFromNavRow, LocaleController.getString(R.string.HideNewsFromNav)).slug("hideNewsFromNav").setChecked(UsefulConfig.hideNewsFromNav));
            items.add(UItem.asCheck(hideForYouRow, LocaleController.getString(R.string.HideNewsForYou)).slug("hideNewsForYou").setChecked(UsefulConfig.hideNewsForYou));
            items.add(UItem.asShadow(null));
        }

        items.add(UItem.asHeader(LocaleController.getString(R.string.Notifications)));
        items.add(UItem.asCheck(accentAsNotificationColorRow, LocaleController.getString(R.string.AccentAsNotificationColor)).slug("accentAsNotificationColor").setChecked(UsefulConfig.accentAsNotificationColor));
        items.add(UItem.asCheck(silenceNonContactsRow, LocaleController.getString(R.string.SilenceNonContacts)).slug("silenceNonContacts").setChecked(UsefulConfig.silenceNonContacts));
        items.add(UItem.asShadow(LocaleController.getString(R.string.SilenceNonContactsAbout)));

        items.add(UItem.asHeader(LocaleController.getString(R.string.UserColorTabProfile)));
        items.add(TextSettingsCellFactory.of(nameOrderRow, LocaleController.getString(R.string.NameOrder), switch (UsefulConfig.nameOrder) {
            case 2 -> LocaleController.getString(R.string.LastFirst);
            default -> LocaleController.getString(R.string.FirstLast);
        }).slug("nameOrder"));
        items.add(TextSettingsCellFactory.of(idTypeRow, LocaleController.getString(R.string.IdType), switch (UsefulConfig.idType) {
            case UsefulConfig.ID_TYPE_HIDDEN -> LocaleController.getString(R.string.IdTypeHidden);
            case UsefulConfig.ID_TYPE_BOTAPI -> LocaleController.getString(R.string.IdTypeBOTAPI);
            default -> LocaleController.getString(R.string.IdTypeAPI);
        }).slug("idType"));
        items.add(UItem.asShadow(LocaleController.getString(R.string.IdTypeAbout)));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            items.add(UItem.asHeader(LocaleController.getString(R.string.Streaming)));
            items.add(TextSettingsCellFactory.of(externalStreamingProtocolRow, LocaleController.getString(R.string.ExternalStreamingProtocol),
                    LocaleController.getString(UsefulConfig.forceHttpStreaming ?
                            R.string.ExternalStreamingProtocolHttp :
                            R.string.ExternalStreamingProtocolContentProvider)).slug("externalStreamingProtocol"));
            items.add(UItem.asShadow(LocaleController.getString(R.string.ExternalStreamingProtocolDescription)));
        }

        items.add(UItem.asHeader(LocaleController.getString(R.string.General)));
        items.add(UItem.asCheck(disabledInstantCameraRow, LocaleController.getString(R.string.DisableInstantCamera)).slug("disabledInstantCamera").setChecked(UsefulConfig.disableInstantCamera));
        items.add(UItem.asCheck(askBeforeCallRow, LocaleController.getString(R.string.AskBeforeCalling)).slug("askBeforeCall").setChecked(UsefulConfig.askBeforeCall));
        items.add(UItem.asCheck(openArchiveOnPullRow, LocaleController.getString(R.string.OpenArchiveOnPull)).slug("openArchiveOnPull").setChecked(UsefulConfig.openArchiveOnPull));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        var id = item.id;
        if (id == ipv6Row) {
            UsefulConfig.togglePreferIPv6();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.preferIPv6);
            }
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    ConnectionsManager.getInstance(a).checkConnection();
                }
            }
        } else if (id == disabledInstantCameraRow) {
            UsefulConfig.toggleDisableInstantCamera();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.disableInstantCamera);
            }
        } else if (id == nameOrderRow) {
            ArrayList<String> arrayList = new ArrayList<>();
            ArrayList<Integer> types = new ArrayList<>();
            arrayList.add(LocaleController.getString(R.string.FirstLast));
            types.add(1);
            arrayList.add(LocaleController.getString(R.string.LastFirst));
            types.add(2);
            showPopup(arrayList, types.indexOf(UsefulConfig.nameOrder), item, view, i -> {
                UsefulConfig.setNameOrder(types.get(i));
                listView.adapter.notifyItemChanged(position, PARTIAL);
                parentLayout.rebuildAllFragmentViews(false, false);
            });
        } else if (id == translationProviderRow) {
            var oldProvider = UsefulConfig.translationProvider;
            Translator.showTranslationProviderSelector(this, view, param -> {
                item.textValue = getTranslationProvider();
                listView.adapter.notifyItemChanged(position, PARTIAL);
                if (!param) {
                    updateLanguageItems();
                }
                var newProvider = UsefulConfig.translationProvider;
                if (!oldProvider.equals(newProvider)) {
                    if (Translator.PROVIDER_DEEPL.equals(oldProvider)) {
                        notifyItemRemoved(deeplAuthRow);
                        updateRows();
                    } else if (Translator.PROVIDER_DEEPL.equals(newProvider)) {
                        updateRows();
                        notifyItemInserted(deeplAuthRow);
                    }
                }
            });
        } else if (id == translationTargetRow) {
            Translator.showTranslationTargetSelector(this, view, this::updateLanguageItems);
        } else if (id == openArchiveOnPullRow) {
            UsefulConfig.toggleOpenArchiveOnPull();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.openArchiveOnPull);
            }
        } else if (id == askBeforeCallRow) {
            UsefulConfig.toggleAskBeforeCall();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.askBeforeCall);
            }
        } else if (id == idTypeRow) {
            ArrayList<String> arrayList = new ArrayList<>();
            ArrayList<Integer> types = new ArrayList<>();
            arrayList.add(LocaleController.getString(R.string.IdTypeHidden));
            types.add(UsefulConfig.ID_TYPE_HIDDEN);
            arrayList.add(LocaleController.getString(R.string.IdTypeAPI));
            types.add(UsefulConfig.ID_TYPE_API);
            arrayList.add(LocaleController.getString(R.string.IdTypeBOTAPI));
            types.add(UsefulConfig.ID_TYPE_BOTAPI);
            showPopup(arrayList, types.indexOf(UsefulConfig.idType), item, view, i -> {
                UsefulConfig.setIdType(types.get(i));
                listView.adapter.notifyItemChanged(position, PARTIAL);
                parentLayout.rebuildAllFragmentViews(false, false);
            });
        } else if (id == accentAsNotificationColorRow) {
            UsefulConfig.toggleAccentAsNotificationColor();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.accentAsNotificationColor);
            }
        } else if (id == silenceNonContactsRow) {
            UsefulConfig.toggleSilenceNonContacts();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.silenceNonContacts);
            }
        } else if (id == translatorTypeRow) {
            int oldType = UsefulConfig.transType;
            Translator.showTranslatorTypeSelector(this, view, () -> {
                int newType = UsefulConfig.transType;
                item.textValue = getTranslatorType();
                listView.adapter.notifyItemChanged(position, PARTIAL);
                if (oldType != newType) {
                    int count = 4;
                    if (oldType == UsefulConfig.TRANS_TYPE_NEKO || newType == UsefulConfig.TRANS_TYPE_NEKO) {
                        count++;
                    }
                    if (Translator.PROVIDER_DEEPL.equals(UsefulConfig.translationProvider)) {
                        count++;
                    }
                    if (oldType == UsefulConfig.TRANS_TYPE_EXTERNAL) {
                        notifyItemRemoved(translatorExternalAppRow);
                        updateRows();
                        notifyItemRangeInserted(translationProviderRow, count);
                    } else if (newType == UsefulConfig.TRANS_TYPE_EXTERNAL) {
                        notifyItemRangeRemoved(translationProviderRow, count);
                        updateRows();
                        notifyItemInserted(translatorExternalAppRow);
                    } else if (oldType == UsefulConfig.TRANS_TYPE_NEKO) {
                        notifyItemRemoved(showOriginalRow);
                        updateRows();
                    } else if (newType == UsefulConfig.TRANS_TYPE_NEKO) {
                        updateRows();
                        notifyItemInserted(showOriginalRow);
                    }
                }
            });
        } else if (id == doNotTranslateRow) {
            presentFragment(new UsefulLanguagesSelectActivity(UsefulLanguagesSelectActivity.TYPE_RESTRICTED));
        } else if (id == autoTranslateRow) {
            UsefulConfig.toggleAutoTranslate();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.autoTranslate);
            }
        } else if (id == showOriginalRow) {
            UsefulConfig.toggleShowOriginal();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.showOriginal);
            }
        } else if (id == translatorExternalAppRow) {
            Translator.showTranslationProviderSelector(this, view, param -> {
                item.textValue = getTranslatorExternalApp();
                listView.adapter.notifyItemChanged(position, PARTIAL);
            });
        } else if (id == deeplAuthRow) {
            var idInfo = DeepLOAuth.getIdInfo();
            if (idInfo != null) {
                var options = ItemOptions.makeOptions(this, view);
                options.setScrimViewBackground(listView.getClipBackground(view));
                options.addText(idInfo.email, 13);
                options.addGap();
                options.add(R.drawable.msg_leave, LocaleController.getString(R.string.LogOut), true, () -> {
                    DeepLOAuth.clearToken();
                    item.textValue = getDeepLState();
                    listView.adapter.notifyItemChanged(position, PARTIAL);
                });
                options.show();
            } else {
                DeepLOAuth.startOAuth(this, () -> {
                    item.textValue = getDeepLState();
                    notifyItemChanged(deeplAuthRow, PARTIAL);
                });
            }
        } else if (id == externalStreamingProtocolRow) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(LocaleController.getString(R.string.ExternalStreamingProtocolContentProvider));
            arrayList.add(LocaleController.getString(R.string.ExternalStreamingProtocolHttp));
            showPopup(arrayList, UsefulConfig.forceHttpStreaming ? 1 : 0, item, view, i -> {
                UsefulConfig.setForceHttpStreaming(i == 1);
                listView.adapter.notifyItemChanged(position, PARTIAL);
            });
        } else if (id == hideNewsFromNavRow) {
            UsefulConfig.toggleHideNewsFromNav();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.hideNewsFromNav);
            }
        } else if (id == hideForYouRow) {
            UsefulConfig.toggleHideNewsForYou();
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(UsefulConfig.hideNewsForYou);
            }
            parentLayout.rebuildAllFragmentViews(false, false);
        }
    }

    private void updateLanguageItems() {
        if (listView == null) return;
        var restrictedLanguageItem = listView.findItemByItemId(doNotTranslateRow);
        if (restrictedLanguageItem != null) {
            restrictedLanguageItem.textValue = getRestrictedLanguages();
            notifyItemChanged(doNotTranslateRow, PARTIAL);
        }
        var translationTargetItem = listView.findItemByItemId(translationTargetRow);
        if (translationTargetItem != null) {
            translationTargetItem.textValue = getTranslationTarget();
            notifyItemChanged(translationTargetRow, PARTIAL);
        }
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.General);
    }

    @Override
    protected String getKey() {
        return "g";
    }

    @Override
    public void onResume() {
        super.onResume();
        updateLanguageItems();
    }
}
