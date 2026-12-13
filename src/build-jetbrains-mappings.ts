import { mkdirSync, readdirSync, writeFileSync } from "fs";
import { dirname, join } from "path";
import fileExtensions from "./shared/fileExtensions";
import fileNames from "./shared/fileNames";
import folderNames from "./shared/folderNames";
import languageIds from "./shared/languageIds";

const outputPath = join(process.cwd(), "src", "main", "resources", "bearded-icons-mappings.json");
const iconDirectory = join(process.cwd(), "src", "shared", "icons");
const availableIcons = new Set(
  readdirSync(iconDirectory)
    .filter((name) => name.endsWith(".svg"))
    .map((name) => name.slice(0, -4)),
);
const keepAvailableIcons = (mappings: Record<string, string>) =>
  Object.fromEntries(Object.entries(mappings).filter(([, icon]) => availableIcons.has(icon)));
const folders = Object.fromEntries(
  Object.entries(folderNames).flatMap(([name, folderIcon]) => {
    const icon = folderIcon.replace(/^_fd_/, "");
    return availableIcons.has(icon) ? [[name, icon]] : [];
  }),
);
const folderGroupsWithoutIcons = new Set(Object.values(folderNames)).size - new Set(Object.values(folders)).size;

const mappings = {
  fileNames: keepAvailableIcons(fileNames),
  fileExtensions: keepAvailableIcons(fileExtensions),
  fileTypes: keepAvailableIcons(languageIds),
  folders,
};

mkdirSync(dirname(outputPath), { recursive: true });
writeFileSync(outputPath, JSON.stringify(mappings, null, 2));
console.log(
  `Skipped missing SVG mappings: ${Object.values(fileNames).length - Object.keys(mappings.fileNames).length} file names, ` +
    `${Object.values(fileExtensions).length - Object.keys(mappings.fileExtensions).length} extensions, ` +
    `${Object.values(languageIds).length - Object.keys(mappings.fileTypes).length} file types, ` +
    `${folderGroupsWithoutIcons} folder groups without a matching SVG`,
);
console.log(`JetBrains mappings written to ${outputPath}`);
