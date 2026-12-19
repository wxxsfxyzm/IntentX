// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.twotone.AddToHomeScreen
import androidx.compose.material.icons.automirrored.twotone.MenuOpen
import androidx.compose.material.icons.automirrored.twotone.PlaylistPlay
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.twotone.Animation
import androidx.compose.material.icons.twotone.Apps
import androidx.compose.material.icons.twotone.AutoMode
import androidx.compose.material.icons.twotone.BlurOn
import androidx.compose.material.icons.twotone.Code
import androidx.compose.material.icons.twotone.Copyright
import androidx.compose.material.icons.twotone.DashboardCustomize
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.DesignServices
import androidx.compose.material.icons.twotone.DoNotDisturbOn
import androidx.compose.material.icons.twotone.Edit
import androidx.compose.material.icons.twotone.FileDownload
import androidx.compose.material.icons.twotone.FileUpload
import androidx.compose.material.icons.twotone.FolderOpen
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.InvertColors
import androidx.compose.material.icons.twotone.Link
import androidx.compose.material.icons.twotone.RocketLaunch
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.SettingsSuggest
import androidx.compose.material.icons.twotone.Style
import androidx.compose.material.icons.twotone.SwapHoriz
import androidx.compose.material.icons.twotone.SystemUpdate
import androidx.compose.material.icons.twotone.Tag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Background
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.CinematicEffect
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Cycle
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.DisplayBrightness
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.FlipRight
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.HtmlViewer
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Key
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.NoContent
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Playlist
import top.yukonga.miuix.kmp.icon.symbol.Prohibit
import top.yukonga.miuix.kmp.icon.symbol.Rocket
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.SidebarCollapse
import top.yukonga.miuix.kmp.icon.symbol.SidebarExpand
import top.yukonga.miuix.kmp.icon.symbol.SystemUpdate
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.ThemeCategories
import top.yukonga.miuix.kmp.icon.symbol.Wallpaper
import top.yukonga.miuix.kmp.icon.symbol.Widget
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * Icons used by IntentX. Each resolves to its Miuix symbol under the Miuix theme and to the
 * Material icon otherwise, so screens never mix the two families.
 */
object AppIcons {
    val Catalog: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Catalog else Icons.TwoTone.Apps

    val Info: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Info else Icons.TwoTone.Info

    val ViewSourceCode: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.ViewSourceCode else Icons.TwoTone.Code

    val OpenSourceLicense: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.OpenSourceLicense else Icons.TwoTone.Copyright

    val Update: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Update else Icons.TwoTone.SystemUpdate

    val Edit: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Edit else Icons.TwoTone.Edit

    val OpenLink: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.OpenLink else Icons.TwoTone.Link

    val OpenFile: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.OpenFile else Icons.TwoTone.FolderOpen

    val Templates: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Templates else Icons.TwoTone.DashboardCustomize

    val Import: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Import else Icons.TwoTone.FileDownload

    val Export: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Export else Icons.TwoTone.FileUpload

    val Delete: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Delete else Icons.TwoTone.Delete

    val Save: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Save else Icons.TwoTone.Save

    val AddToHomeScreen: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.AddToHomeScreen else Icons.AutoMirrored.TwoTone.AddToHomeScreen

    val Launcher: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Launcher else Icons.TwoTone.RocketLaunch

    val Launch: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Launch else Icons.Outlined.PlayArrow

    val Blur: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Blur else Icons.TwoTone.BlurOn

    val SavedIntents: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.SavedIntents else Icons.AutoMirrored.TwoTone.PlaylistPlay

    val SettingsSuggest: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.SettingsSuggest else Icons.TwoTone.SettingsSuggest

    val ArrowBack: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.ArrowBack else Icons.AutoMirrored.Rounded.ArrowBack

    val ChevronForward: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.ChevronForward else Icons.AutoMirrored.Rounded.KeyboardArrowRight

    val None: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.None else Icons.TwoTone.DoNotDisturbOn

    val AutoAuthorizer: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.AutoAuthorizer else Icons.TwoTone.AutoMode

    val Root: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Root else Icons.TwoTone.Tag

    val Palette: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Palette else Icons.TwoTone.Style

    val ColorSpec: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.ColorSpec else Icons.TwoTone.DesignServices

    val DarkMode: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.DarkMode else Icons.Default.DarkMode

    val PureBlack: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.PureBlack else Icons.Default.Contrast

    val DynamicColor: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.DynamicColor else Icons.TwoTone.InvertColors

    val PredictiveBack: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.PredictiveBack else Icons.TwoTone.Animation

    val PredictiveBackDirection: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.PredictiveBackDirection else Icons.TwoTone.SwapHoriz

    val ArrowDropDown: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.ArrowDropDown else Icons.Rounded.KeyboardArrowDown

    val Menu: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Menu else Icons.Filled.Menu

    val MenuOpen: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.MenuOpen else Icons.AutoMirrored.TwoTone.MenuOpen

    val Add: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Add else Icons.Outlined.Add

    val Check: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Check else Icons.Filled.Check

    val Close: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Close else Icons.Outlined.Close

    val Search: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Search else Icons.Outlined.Search

    val More: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.More else Icons.Outlined.MoreVert

    val Empty: ImageVector
        @Composable @ReadOnlyComposable
        get() = if (InstallerTheme.useMiuix) MiuixSymbols.Empty else Icons.Outlined.Layers
}

/** Miuix symbols materialized once; [toImageVector] builds a new vector on every call. */
private object MiuixSymbols {
    val Catalog by lazy { MiuixIcons.Symbol.GridView.toImageVector() }
    val Info by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val ViewSourceCode by lazy { MiuixIcons.Symbol.HtmlViewer.toImageVector() }
    val OpenSourceLicense by lazy { MiuixIcons.Symbol.Document.toImageVector() }
    val Update by lazy { MiuixIcons.Symbol.SystemUpdate.toImageVector() }
    val Edit by lazy { MiuixIcons.Symbol.Edit.toImageVector() }
    val OpenLink by lazy { MiuixIcons.Symbol.Link.toImageVector() }
    val OpenFile by lazy { MiuixIcons.Symbol.Folder.toImageVector() }
    val Templates by lazy { MiuixIcons.Symbol.Widget.toImageVector() }
    val Import by lazy { MiuixIcons.Symbol.Import.toImageVector() }
    val Export by lazy { MiuixIcons.Symbol.Share.toImageVector() }
    val Delete by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
    val Save by lazy { MiuixIcons.Symbol.Save.toImageVector() }
    val AddToHomeScreen by lazy { MiuixIcons.Symbol.HomeScreen.toImageVector() }
    val Launcher by lazy { MiuixIcons.Symbol.Rocket.toImageVector() }
    val Launch by lazy { MiuixIcons.Symbol.Play.toImageVector() }
    val Blur by lazy { MiuixIcons.Symbol.CinematicEffect.toImageVector() }
    val SavedIntents by lazy { MiuixIcons.Symbol.Playlist.toImageVector() }
    val SettingsSuggest by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    val ArrowBack by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector() }
    val ChevronForward by lazy { MiuixIcons.Symbol.ChevronForward.toImageVector() }
    val None by lazy { MiuixIcons.Symbol.Prohibit.toImageVector() }
    val AutoAuthorizer by lazy { MiuixIcons.Symbol.Cycle.toImageVector() }
    val Root by lazy { MiuixIcons.Symbol.Key.toImageVector() }
    val Palette by lazy { MiuixIcons.Symbol.Theme.toImageVector() }
    val ColorSpec by lazy { MiuixIcons.Symbol.ThemeCategories.toImageVector() }
    val DarkMode by lazy { MiuixIcons.Symbol.DisplayBrightness.toImageVector() }
    val PureBlack by lazy { MiuixIcons.Symbol.Background.toImageVector() }
    val DynamicColor by lazy { MiuixIcons.Symbol.Wallpaper.toImageVector() }
    val PredictiveBack by lazy { MiuixIcons.Symbol.Back.toImageVector() }
    val PredictiveBackDirection by lazy { MiuixIcons.Symbol.FlipRight.toImageVector() }
    val ArrowDropDown by lazy { MiuixIcons.Symbol.ExpandMore1.toImageVector() }
    val Menu by lazy { MiuixIcons.Symbol.SidebarExpand.toImageVector() }
    val MenuOpen by lazy { MiuixIcons.Symbol.SidebarCollapse.toImageVector() }
    val Add by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val Check by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    val Close by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
    val Search by lazy { MiuixIcons.Symbol.Search.toImageVector() }
    val More by lazy { MiuixIcons.Symbol.More.toImageVector() }
    val Empty by lazy { MiuixIcons.Symbol.NoContent.toImageVector() }
}
