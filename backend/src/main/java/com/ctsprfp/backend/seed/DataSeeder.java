package com.ctsprfp.backend.seed;

import com.ctsprfp.backend.actions.Action;
import com.ctsprfp.backend.actions.ActionRepository;
import com.ctsprfp.backend.actions.EtatExecution;
import com.ctsprfp.backend.documents.Document;
import com.ctsprfp.backend.documents.DocumentRepository;
import com.ctsprfp.backend.documents.StorageProperties;
import com.ctsprfp.backend.referentiels.AxeStrategique;
import com.ctsprfp.backend.referentiels.AxeStrategiqueRepository;
import com.ctsprfp.backend.referentiels.StructurePorteuse;
import com.ctsprfp.backend.referentiels.StructurePorteuseRepository;
import com.ctsprfp.backend.reformes.Reforme;
import com.ctsprfp.backend.reformes.ReformeRepository;
import com.ctsprfp.backend.reformes.StatutReforme;
import com.ctsprfp.backend.users.Pole;
import com.ctsprfp.backend.users.PoleRepository;
import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;
import com.ctsprfp.backend.users.UserRepository;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Peuple la base avec un jeu de données de démonstration riche (plusieurs pôles, réformes,
 * actions, documents) au premier démarrage (base vide). Contrôlé par app.seed.enabled
 * (voir application.yml) — à désactiver en production réelle.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PoleRepository poleRepository;
    private final AxeStrategiqueRepository axeRepository;
    private final StructurePorteuseRepository structureRepository;
    private final ReformeRepository reformeRepository;
    private final ActionRepository actionRepository;
    private final DocumentRepository documentRepository;
    private final PasswordEncoder passwordEncoder;
    private final StorageProperties storageProperties;

    private static final String[] ACTION_TEMPLATES = {
            "Diagnostic et cadrage méthodologique",
            "Élaboration des textes et outils techniques",
            "Formation et renforcement des capacités des acteurs",
            "Déploiement pilote dans les structures cibles",
            "Généralisation et déploiement national",
            "Évaluation à mi-parcours et ajustements",
            "Capitalisation et rapport de clôture",
    };

    private static final String[] INDICATEURS = {
            "Taux d'exécution des activités prévues",
            "Nombre de structures/agents couverts",
            "Document de référence validé et diffusé",
            "Rapport de suivi trimestriel produit",
            "Taux de conformité aux nouvelles procédures",
    };

    private record ReformeSeed(
            String titre, int poleIdx, int axeIdx, int structIdx,
            StatutReforme statut, int avancement, long startMonthsAgo, long durationMonths
    ) {
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Données déjà présentes, seed ignoré.");
            return;
        }
        log.info("Initialisation des données de démonstration CTSP-RFP...");

        List<Pole> poles = seedPoles();
        List<AxeStrategique> axes = seedAxes();
        List<StructurePorteuse> structures = seedStructures();
        User admin = seedGlobalUsers();
        List<User[]> poleUsers = seedPoleUsers(poles);

        int reformeCounter = 0;
        int documentCounter = 0;
        for (ReformeSeed seed : buildReformeSeeds()) {
            Pole pole = poles.get(seed.poleIdx());
            AxeStrategique axe = axes.get(seed.axeIdx());
            StructurePorteuse structure = structures.get(seed.structIdx());
            User chef = poleUsers.get(seed.poleIdx())[0];
            User assistant = poleUsers.get(seed.poleIdx())[1];

            LocalDate dateDebut = LocalDate.now().minusMonths(seed.startMonthsAgo());
            LocalDate dateFinPrevue = dateDebut.plusMonths(seed.durationMonths());
            LocalDate dateFinReelle = seed.statut() == StatutReforme.ACHEVEE ? dateFinPrevue.minusDays(10) : null;

            String description = "Réforme portée par " + structure.getNom() + " dans le cadre de l'axe stratégique « "
                    + axe.getNom() + " ». Pilotage assuré par le " + pole.getNom() + ".";

            Reforme reforme = reformeRepository.save(Reforme.builder()
                    .intitule(seed.titre())
                    .description(description)
                    .axeStrategique(axe)
                    .pole(pole)
                    .structurePorteuse(structure)
                    .responsable(chef)
                    .dateDebut(dateDebut)
                    .dateFinPrevue(dateFinPrevue)
                    .dateFinReelle(dateFinReelle)
                    .statut(seed.statut())
                    .niveauAvancement(seed.avancement())
                    .createdBy(admin)
                    .build());

            int totalActions = 2 + (reformeCounter % 3);
            for (int i = 0; i < totalActions; i++) {
                EtatExecution etat = pickActionEtat(i, totalActions, seed.statut(), seed.avancement());
                long echeanceOffset = Math.max(1, seed.durationMonths() * (i + 1) / totalActions);
                User responsableAction = (i % 2 == 0) ? chef : assistant;

                Action action = actionRepository.save(Action.builder()
                        .reforme(reforme)
                        .intitule(ACTION_TEMPLATES[i % ACTION_TEMPLATES.length])
                        .responsable(responsableAction)
                        .echeance(dateDebut.plusMonths(echeanceOffset))
                        .indicateurAssocie(INDICATEURS[(reformeCounter + i) % INDICATEURS.length])
                        .etatExecution(etat)
                        .commentaires(etat == EtatExecution.EN_RETARD
                                ? "Retard lié à des contraintes de ressources et de calendrier" : null)
                        .build());

                if (i == 0 && reformeCounter % 3 == 0) {
                    seedDocument(reforme, action, "Note de cadrage", responsableAction);
                    documentCounter++;
                }
                if (i == totalActions - 1 && reformeCounter % 4 == 0) {
                    seedDocument(reforme, action, "Rapport d'avancement", responsableAction);
                    documentCounter++;
                }
            }
            reformeCounter++;
        }

        log.info("Données de démonstration créées : {} pôles, {} axes, {} structures, {} réformes, {} documents.",
                poles.size(), axes.size(), structures.size(), reformeCounter, documentCounter);
    }

    private List<Pole> seedPoles() {
        List<Pole> poles = new ArrayList<>();
        poles.add(poleRepository.save(Pole.builder()
                .nom("Pôle Réformes Budgétaires")
                .description("Suivi des réformes relatives à la budgétisation et à l'exécution budgétaire")
                .build()));
        poles.add(poleRepository.save(Pole.builder()
                .nom("Pôle Réformes Fiscales")
                .description("Suivi des réformes relatives à la mobilisation des recettes fiscales")
                .build()));
        poles.add(poleRepository.save(Pole.builder()
                .nom("Pôle Gestion de la Dette")
                .description("Suivi des réformes relatives à la gestion de la dette publique")
                .build()));
        poles.add(poleRepository.save(Pole.builder()
                .nom("Pôle Contrôle et Audit Interne")
                .description("Suivi des réformes relatives au contrôle interne et à l'audit des finances publiques")
                .build()));
        return poles;
    }

    private List<AxeStrategique> seedAxes() {
        List<AxeStrategique> axes = new ArrayList<>();
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Modernisation du cadre budgétaire")
                .description("Transition vers la budgétisation par programme et amélioration de la performance")
                .build()));
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Amélioration de la gestion des finances publiques")
                .description("Renforcement de la transparence et de l'efficacité de la gestion des finances publiques")
                .build()));
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Renforcement du contrôle interne")
                .description("Consolidation des dispositifs de contrôle et d'audit interne")
                .build()));
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Mobilisation des recettes intérieures")
                .description("Élargissement de l'assiette fiscale et amélioration du recouvrement")
                .build()));
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Gestion durable de la dette publique")
                .description("Soutenabilité et sécurisation du financement de l'État")
                .build()));
        axes.add(axeRepository.save(AxeStrategique.builder()
                .nom("Transparence et redevabilité budgétaire")
                .description("Ouverture des données budgétaires et reddition de comptes")
                .build()));
        return axes;
    }

    private List<StructurePorteuse> seedStructures() {
        List<StructurePorteuse> structures = new ArrayList<>();
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Direction Générale du Budget").sigle("DGB").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Direction Générale des Impôts et des Domaines").sigle("DGID").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Direction Générale du Trésor et de la Comptabilité Publique").sigle("DGTCP").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Direction Générale des Affaires Économiques").sigle("DGAE").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Cellule Technique de Suivi des Programmes et de la Réforme des Finances Publiques")
                .sigle("CTSP-RFP").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Autorité de Régulation des Marchés Publics").sigle("ARMP").build()));
        structures.add(structureRepository.save(StructurePorteuse.builder()
                .nom("Inspection Générale des Finances").sigle("IGF").build()));
        return structures;
    }

    private User seedGlobalUsers() {
        User admin = userRepository.save(User.builder()
                .nom("Administrateur").prenom("Système")
                .email("admin@ctsprfp.bj")
                .motDePasseHash(passwordEncoder.encode("Admin@2026"))
                .role(Role.ADMIN).actif(true).build());

        userRepository.save(User.builder()
                .nom("Secrétaire").prenom("Exécutif")
                .email("secretaire.executif@ctsprfp.bj")
                .motDePasseHash(passwordEncoder.encode("SecEx@2026"))
                .role(Role.SECRETAIRE_EXECUTIF).actif(true).build());

        userRepository.save(User.builder()
                .nom("Lecteur").prenom("Externe")
                .email("lecteur@ctsprfp.bj")
                .motDePasseHash(passwordEncoder.encode("Lecteur@2026"))
                .role(Role.LECTEUR).actif(true).build());

        return admin;
    }

    /** Un couple {chef, assistant} par pôle, dans l'ordre de {@link #seedPoles()}. */
    private List<User[]> seedPoleUsers(List<Pole> poles) {
        List<User[]> result = new ArrayList<>();

        result.add(new User[]{
                userRepository.save(User.builder()
                        .nom("Chef").prenom("de Pôle")
                        .email("chef.pole@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("ChefPole@2026"))
                        .role(Role.CHEF_POLE).pole(poles.get(0)).actif(true).build()),
                userRepository.save(User.builder()
                        .nom("Assistant").prenom("Technique")
                        .email("assistant.technique@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("Assist@2026"))
                        .role(Role.ASSISTANT_TECHNIQUE).pole(poles.get(0)).actif(true).build()),
        });

        result.add(new User[]{
                userRepository.save(User.builder()
                        .nom("Chef").prenom("Fiscal")
                        .email("chef.pole.fiscal@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("ChefFiscal@2026"))
                        .role(Role.CHEF_POLE).pole(poles.get(1)).actif(true).build()),
                userRepository.save(User.builder()
                        .nom("Assistant").prenom("Fiscal")
                        .email("assistant.fiscal@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("AssistFiscal@2026"))
                        .role(Role.ASSISTANT_TECHNIQUE).pole(poles.get(1)).actif(true).build()),
        });

        result.add(new User[]{
                userRepository.save(User.builder()
                        .nom("Chef").prenom("Dette")
                        .email("chef.pole.dette@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("ChefDette@2026"))
                        .role(Role.CHEF_POLE).pole(poles.get(2)).actif(true).build()),
                userRepository.save(User.builder()
                        .nom("Assistant").prenom("Dette")
                        .email("assistant.dette@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("AssistDette@2026"))
                        .role(Role.ASSISTANT_TECHNIQUE).pole(poles.get(2)).actif(true).build()),
        });

        result.add(new User[]{
                userRepository.save(User.builder()
                        .nom("Chef").prenom("Contrôle")
                        .email("chef.pole.controle@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("ChefControle@2026"))
                        .role(Role.CHEF_POLE).pole(poles.get(3)).actif(true).build()),
                userRepository.save(User.builder()
                        .nom("Assistant").prenom("Contrôle")
                        .email("assistant.controle@ctsprfp.bj")
                        .motDePasseHash(passwordEncoder.encode("AssistControle@2026"))
                        .role(Role.ASSISTANT_TECHNIQUE).pole(poles.get(3)).actif(true).build()),
        });

        return result;
    }

    private List<ReformeSeed> buildReformeSeeds() {
        List<ReformeSeed> seeds = new ArrayList<>();
        // Pôle 0 — Réformes Budgétaires
        seeds.add(new ReformeSeed("Mise en œuvre de la budgétisation par programme",
                0, 0, 0, StatutReforme.EN_COURS, 62, 18, 30));
        seeds.add(new ReformeSeed("Déploiement du Système Intégré de Gestion des Finances Publiques (SIGFiP)",
                0, 1, 0, StatutReforme.EN_COURS, 45, 12, 36));
        seeds.add(new ReformeSeed("Réforme de la nomenclature budgétaire et comptable",
                0, 0, 2, StatutReforme.ACHEVEE, 100, 30, 18));
        seeds.add(new ReformeSeed("Amélioration du processus d'élaboration du budget-programme",
                0, 5, 0, StatutReforme.NON_DEMARREE, 0, -2, 20));
        seeds.add(new ReformeSeed("Renforcement de la gestion des investissements publics (PIP)",
                0, 1, 3, StatutReforme.EN_RETARD, 35, 24, 20));
        seeds.add(new ReformeSeed("Digitalisation de la chaîne de la dépense publique",
                0, 0, 2, StatutReforme.SUSPENDUE, 20, 20, 24));

        // Pôle 1 — Réformes Fiscales
        seeds.add(new ReformeSeed("Modernisation du recouvrement de la TVA",
                1, 3, 1, StatutReforme.EN_COURS, 55, 14, 24));
        seeds.add(new ReformeSeed("Élargissement de l'assiette fiscale",
                1, 3, 1, StatutReforme.EN_COURS, 40, 10, 20));
        seeds.add(new ReformeSeed("Renforcement de la lutte contre la fraude et l'évasion fiscale",
                1, 2, 1, StatutReforme.EN_RETARD, 30, 22, 18));
        seeds.add(new ReformeSeed("Dématérialisation des procédures fiscales (e-tax)",
                1, 3, 1, StatutReforme.ACHEVEE, 100, 36, 24));
        seeds.add(new ReformeSeed("Mise en œuvre du cadastre fiscal informatisé",
                1, 3, 1, StatutReforme.NON_DEMARREE, 0, -3, 30));
        seeds.add(new ReformeSeed("Simplification du régime fiscal des petites entreprises",
                1, 5, 1, StatutReforme.EN_COURS, 68, 9, 15));

        // Pôle 2 — Gestion de la Dette
        seeds.add(new ReformeSeed("Stratégie de gestion de la dette à moyen terme",
                2, 4, 2, StatutReforme.EN_COURS, 58, 16, 24));
        seeds.add(new ReformeSeed("Renforcement du cadre de soutenabilité de la dette",
                2, 4, 2, StatutReforme.EN_COURS, 44, 11, 20));
        seeds.add(new ReformeSeed("Mise en place d'un système d'alerte sur les risques budgétaires",
                2, 4, 2, StatutReforme.NON_DEMARREE, 0, -1, 18));
        seeds.add(new ReformeSeed("Développement du marché des titres publics",
                2, 4, 2, StatutReforme.ACHEVEE, 100, 28, 20));
        seeds.add(new ReformeSeed("Amélioration de la gestion de la trésorerie de l'État",
                2, 1, 2, StatutReforme.EN_RETARD, 25, 20, 16));
        seeds.add(new ReformeSeed("Mise en place du compte unique du Trésor",
                2, 1, 2, StatutReforme.SUSPENDUE, 15, 18, 24));

        // Pôle 3 — Contrôle et Audit Interne
        seeds.add(new ReformeSeed("Mise en œuvre des audits de performance",
                3, 2, 6, StatutReforme.EN_COURS, 50, 13, 22));
        seeds.add(new ReformeSeed("Renforcement de l'inspection générale des finances",
                3, 2, 6, StatutReforme.EN_COURS, 37, 9, 18));
        seeds.add(new ReformeSeed("Déploiement du contrôle interne dans les ministères sectoriels",
                3, 2, 4, StatutReforme.EN_RETARD, 28, 21, 18));
        seeds.add(new ReformeSeed("Amélioration de la transparence budgétaire (rapports citoyens)",
                3, 5, 4, StatutReforme.ACHEVEE, 100, 26, 16));
        seeds.add(new ReformeSeed("Modernisation du système de passation des marchés publics",
                3, 2, 5, StatutReforme.EN_COURS, 72, 15, 20));
        seeds.add(new ReformeSeed("Renforcement du contrôle interne budgétaire",
                3, 2, 0, StatutReforme.NON_DEMARREE, 0, -4, 24));

        return seeds;
    }

    private EtatExecution pickActionEtat(int index, int total, StatutReforme statut, int avancement) {
        if (statut == StatutReforme.ACHEVEE) {
            return EtatExecution.TERMINEE;
        }
        if (statut == StatutReforme.NON_DEMARREE) {
            return EtatExecution.NON_DEMARREE;
        }
        double threshold = (double) (index + 1) * 100 / total;
        double step = 100.0 / total;

        if (statut == StatutReforme.SUSPENDUE) {
            return threshold <= avancement ? EtatExecution.TERMINEE : EtatExecution.NON_DEMARREE;
        }
        if (threshold <= avancement) {
            return EtatExecution.TERMINEE;
        }
        if (statut == StatutReforme.EN_RETARD && threshold <= avancement + step) {
            return EtatExecution.EN_RETARD;
        }
        if (threshold <= avancement + step) {
            return EtatExecution.EN_COURS;
        }
        return EtatExecution.NON_DEMARREE;
    }

    private void seedDocument(Reforme reforme, Action action, String label, User uploader) {
        try {
            Path root = Path.of(storageProperties.getLocation()).toAbsolutePath().normalize();
            Files.createDirectories(root);
            String storageKey = UUID.randomUUID() + ".pdf";
            byte[] content = generatePdfBytes(label, reforme.getIntitule());
            Files.write(root.resolve(storageKey), content);

            Document document = Document.builder()
                    .nomFichier(label.replaceAll("[^\\p{L}0-9]+", "_") + ".pdf")
                    .cheminStockage(storageKey)
                    .typeMime("application/pdf")
                    .taille((long) content.length)
                    .reforme(reforme)
                    .action(action)
                    .uploadePar(uploader)
                    .build();
            documentRepository.save(document);
        } catch (IOException ex) {
            throw new IllegalStateException("Échec de génération d'un document de démonstration", ex);
        }
    }

    private byte[] generatePdfBytes(String title, String reformeTitre) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            com.lowagie.text.Document pdf = new com.lowagie.text.Document();
            PdfWriter.getInstance(pdf, out);
            pdf.open();
            pdf.add(new Paragraph(title));
            pdf.add(new Paragraph(reformeTitre));
            pdf.add(new Paragraph("Document de démonstration généré automatiquement — CTSP-RFP."));
            pdf.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Échec de génération du PDF de démonstration", ex);
        }
    }
}
