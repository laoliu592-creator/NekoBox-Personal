//go:build android

package libcore

import (
	"fmt"
	"io"
	"log"
	"os"
	"path/filepath"
	"strconv"

	"golang.org/x/mobile/asset"
)

func extractAssets() {
	useOfficialAssets := intfNB4A.UseOfficialAssets()

	for _, name := range []string{geoipDat, geositeDat, yacdDstFolder} {
		if err := extractAssetName(name, useOfficialAssets); err != nil {
			log.Printf("Extract %s failed: %v", name, err)
		}
	}
}

// Extract bundled APK assets without replacing a working copy until extraction succeeds.
func extractAssetName(name string, useOfficialAssets bool) error {
	replaceable := true

	var version string
	var apkPrefix string
	switch name {
	case geoipDat:
		version = geoipVersion
		apkPrefix = apkAssetPrefixSingBox
	case geositeDat:
		version = geositeVersion
		apkPrefix = apkAssetPrefixSingBox
	case yacdDstFolder:
		version = yacdVersion
		replaceable = false
	default:
		return fmt.Errorf("unsupported asset: %s", name)
	}

	dir := internalAssetsPath
	if replaceable {
		dir = externalAssetsPath
	}
	if err := os.MkdirAll(dir, 0755); err != nil {
		return fmt.Errorf("create asset directory: %w", err)
	}
	dstName := filepath.Join(dir, name)
	versionPath := filepath.Join(dir, version)

	av, err := asset.Open(apkPrefix + version)
	if err != nil {
		return fmt.Errorf("open version in APK: %w", err)
	}
	versionBytes, readErr := io.ReadAll(av)
	closeErr := av.Close()
	if readErr != nil {
		return fmt.Errorf("read version in APK: %w", readErr)
	}
	if closeErr != nil {
		return fmt.Errorf("close version asset: %w", closeErr)
	}
	assetVersion := string(versionBytes)

	doExtract := false
	_, statErr := os.Stat(dstName)
	if os.IsNotExist(statErr) {
		doExtract = true
	} else if statErr != nil {
		return fmt.Errorf("stat existing asset: %w", statErr)
	} else if useOfficialAssets || !replaceable {
		localVersionBytes, err := os.ReadFile(versionPath)
		if err != nil {
			if !os.IsNotExist(err) {
				return fmt.Errorf("read local version: %w", err)
			}
			doExtract = true
		} else {
			localVersion := string(localVersionBytes)
			if localVersion != "Custom" {
				av, parseErr := strconv.ParseUint(assetVersion, 10, 64)
				if parseErr != nil {
					doExtract = assetVersion != localVersion
				} else {
					lv, localParseErr := strconv.ParseUint(localVersion, 10, 64)
					doExtract = localParseErr != nil || av > lv
				}
			}
		}
	}

	if !doExtract {
		return nil
	}

	tmpDst := dstName + ".tmp"
	_ = os.Remove(tmpDst)
	defer os.Remove(tmpDst)

	extractXz := func(f asset.File) error {
		tmpXzName := dstName + ".xz.tmp"
		defer os.Remove(tmpXzName)
		if err := extractAsset(f, tmpXzName); err != nil {
			return fmt.Errorf("copy compressed asset: %w", err)
		}
		if err := Unxz(tmpXzName, tmpDst); err != nil {
			return fmt.Errorf("decompress asset: %w", err)
		}
		return nil
	}

	extractZip := func(f asset.File, outDir string) error {
		tmpZipName := dstName + ".zip.tmp"
		defer os.Remove(tmpZipName)
		if err := extractAsset(f, tmpZipName); err != nil {
			return fmt.Errorf("copy archive: %w", err)
		}
		if err := Unzip(tmpZipName, outDir); err != nil {
			return fmt.Errorf("extract archive: %w", err)
		}
		return nil
	}

	if f, err := asset.Open(apkPrefix + name + ".xz"); err == nil {
		if err := extractXz(f); err != nil {
			return err
		}
		if err := os.Rename(tmpDst, dstName); err != nil {
			return fmt.Errorf("replace asset: %w", err)
		}
	} else if name == yacdDstFolder {
		f, openErr := asset.Open("yacd.zip")
		if openErr != nil {
			return fmt.Errorf("open Yacd archive: %w", openErr)
		}
		if err := extractZip(f, internalAssetsPath); err != nil {
			return err
		}
		matches, err := filepath.Glob(filepath.Join(internalAssetsPath, "Yacd-*"))
		if err != nil {
			return fmt.Errorf("find Yacd directory: %w", err)
		}
		if len(matches) != 1 {
			return fmt.Errorf("found %d Yacd directories, expected 1", len(matches))
		}
		if err := os.RemoveAll(dstName); err != nil {
			return fmt.Errorf("remove old Yacd directory: %w", err)
		}
		if err := os.Rename(matches[0], dstName); err != nil {
			return fmt.Errorf("replace Yacd directory: %w", err)
		}
	} else {
		return fmt.Errorf("asset %s not found in APK", name)
	}

	versionTmp := versionPath + ".tmp"
	if err := os.WriteFile(versionTmp, versionBytes, 0644); err != nil {
		return fmt.Errorf("write version: %w", err)
	}
	if err := os.Rename(versionTmp, versionPath); err != nil {
		_ = os.Remove(versionTmp)
		return fmt.Errorf("replace version: %w", err)
	}
	return nil
}

func extractAsset(i asset.File, path string) error {
	defer i.Close()
	o, err := os.Create(path)
	if err != nil {
		return err
	}
	_, copyErr := io.Copy(o, i)
	closeErr := o.Close()
	if copyErr != nil {
		return copyErr
	}
	if closeErr != nil {
		return closeErr
	}
	log.Println("Extract >>", path)
	return nil
}
