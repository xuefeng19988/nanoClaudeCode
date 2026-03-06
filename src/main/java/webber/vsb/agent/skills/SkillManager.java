package webber.vsb.agent.skills;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import webber.vsb.agent.config.Config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SkillManager {
    private static SkillManager instance;
    private final ObjectMapper mapper = new ObjectMapper();
    private final File skillsFile;
    private List<SkillDefinition> skills = new ArrayList<SkillDefinition>();

    private SkillManager() {
        Config config = Config.getInstance();
        File confDir = new File(config.getWorkDir(), "conf");
        if (!confDir.exists()) {
            confDir.mkdirs();
        }
        this.skillsFile = new File(confDir, "skills.json");

        File legacyRoot = new File(config.getWorkDir(), "skills.json");
        File legacyCode = new File(new File(config.getWorkDir(), "code"), "skills.json");
        if (!this.skillsFile.exists()) {
            if (legacyRoot.exists()) {
                moveFile(legacyRoot, this.skillsFile);
            } else if (legacyCode.exists()) {
                moveFile(legacyCode, this.skillsFile);
            }
        }
        load();
        ensureSelfImprovementSkill();
    }

    public static synchronized SkillManager getInstance() {
        if (instance == null) {
            instance = new SkillManager();
        }
        return instance;
    }

    public synchronized List<SkillDefinition> list() {
        return new ArrayList<SkillDefinition>(skills);
    }

    public synchronized SkillDefinition save(SkillDefinition skill) {
        if (skill == null || skill.getName() == null || skill.getName().trim().isEmpty()) {
            return null;
        }
        String name = skill.getName().trim();
        SkillDefinition existing = null;
        for (SkillDefinition s : skills) {
            if (name.equalsIgnoreCase(s.getName())) {
                existing = s;
                break;
            }
        }
        if (existing == null) {
            skills.add(skill);
        } else {
            existing.setName(name);
            existing.setCategory(skill.getCategory());
            existing.setDescription(skill.getDescription());
            existing.setTemplate(skill.getTemplate());
            existing.setEnabled(skill.isEnabled());
        }
        persist();
        return skill;
    }

    public synchronized boolean hasSkillName(String name) {
        return findSkillByName(name) != null;
    }

    public synchronized SkillDefinition findByName(String name) {
        return findSkillByName(name);
    }

    public synchronized boolean delete(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String target = name.trim();
        boolean removed = false;
        Iterator<SkillDefinition> it = skills.iterator();
        while (it.hasNext()) {
            SkillDefinition skill = it.next();
            if (target.equalsIgnoreCase(skill.getName())) {
                it.remove();
                removed = true;
                break;
            }
        }
        if (removed) {
            persist();
        }
        return removed;
    }

    private synchronized void load() {
        if (!skillsFile.exists()) {
            skills = new ArrayList<SkillDefinition>();
            return;
        }
        try {
            List<SkillDefinition> loaded = mapper.readValue(skillsFile, new TypeReference<List<SkillDefinition>>() {});
            if (loaded == null) {
                skills = new ArrayList<SkillDefinition>();
            } else {
                skills = loaded;
            }
        } catch (IOException e) {
            skills = new ArrayList<SkillDefinition>();
        }
    }

    private synchronized void ensureSelfImprovementSkill() {
        if (findSkillByName("self-improvement") != null) {
            return;
        }
        SkillDefinition skill = new SkillDefinition();
        skill.setName("self-improvement");
        skill.setCategory("自我学习");
        skill.setDescription("记录学习、错误与功能请求到 .learnings");
        skill.setTemplate("请根据输入内容判断属于学习、错误或功能请求，输出对应 Markdown 记录，包含标题、时间、摘要、详情与建议行动。\n输入：{{input}}");
        skills.add(skill);
        persist();
    }


    private SkillDefinition findSkillByName(String name) {
        if (name == null) {
            return null;
        }
        for (SkillDefinition s : skills) {
            if (s != null && s.getName() != null && name.equalsIgnoreCase(s.getName())) {
                return s;
            }
        }
        return null;
    }

    private synchronized void persist() {
        try {
            if (skillsFile.getParentFile() != null && !skillsFile.getParentFile().exists()) {
                skillsFile.getParentFile().mkdirs();
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(skillsFile, skills);
        } catch (IOException e) {
            System.err.println("Failed to save skills.json: " + e.getMessage());
        }
    }

    private void moveFile(File from, File to) {
        if (from == null || to == null) {
            return;
        }
        try {
            if (to.getParentFile() != null && !to.getParentFile().exists()) {
                to.getParentFile().mkdirs();
            }
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Files.delete(from.toPath());
            } catch (IOException ignored) {
            }
        }
    }
}
