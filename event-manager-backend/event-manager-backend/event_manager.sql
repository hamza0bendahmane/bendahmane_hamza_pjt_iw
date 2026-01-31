-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : mar. 16 déc. 2025 à 15:20
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `event_manager`
--

-- --------------------------------------------------------

--
-- Structure de la table `event`
--

CREATE TABLE `event` (
  `id` bigint(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `date` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `location` varchar(255) DEFAULT NULL,
  `organizer` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `event`
--

INSERT INTO `event` (`id`, `title`, `date`, `description`, `location`, `organizer`) VALUES
(1, 'Spring Boot Workshop', '2025-12-17T23:00:00.000Z', 'Learn Spring Boot basics.', 'Sétif', 'Anane'),
(2, 'React Conference', '2025-12-20', 'All about React and frontend development', 'Oran', 'Anane'),
(3, 'Open Source Meetup', '2025-12-25', 'Networking for open source enthusiasts.', 'Constantine', 'Anane'),
(17, 'Formation Angular', '2025-12-24', 'Formation complète deFramework Angular', 'Alger', 'Anane');

-- --------------------------------------------------------

--
-- Structure de la table `event_media`
--

CREATE TABLE `event_media` (
  `id` bigint(20) NOT NULL,
  `file_url` varchar(255) DEFAULT NULL,
  `file_type` enum('image','video','document') NOT NULL,
  `event_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `event_media`
--

INSERT INTO `event_media` (`id`, `file_url`, `file_type`, `event_id`) VALUES
(1, 'Spring_boot.jpg', 'image', 1),
(2, 'React_Conferences.png', 'image', 2),
(3, 'Open_Source.jpg', 'image', 3),
(4, 'Angular.jpg', 'image', 17);

-- --------------------------------------------------------

--
-- Structure de la table `notifications`
--

CREATE TABLE `notifications` (
  `id` bigint(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `event_id` bigint(20) DEFAULT NULL,
  `message` varchar(255) DEFAULT NULL,
  `type` enum('CONFIRMATION','UPDATE','REMINDER','CANCELLED') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `notifications`
--

INSERT INTO `notifications` (`id`, `user_id`, `event_id`, `message`, `type`) VALUES
(1, 10, 1, 'Votre participation est confirmée', 'CONFIRMATION'),
(2, 11, 2, 'Mise à jour de l\'événement', 'UPDATE'),
(5, 10, 1, 'L\'événement \"Spring Boot Workshop\" a été mis à jour.', 'UPDATE'),
(6, 17, 1, 'L\'événement \"Spring Boot Workshop\" a été mis à jour.', 'UPDATE'),
(7, 10, 2, 'Votre participation à React Conference est confirmée', 'CONFIRMATION'),
(8, 10, 3, 'Votre participation à Open Source Meetup est confirmée', 'CONFIRMATION'),
(10, 10, 17, 'Votre participation à Formation Angular est confirmée', 'CONFIRMATION'),
(15, 11, 2, 'Mise à jour de l\'événement', 'UPDATE'),
(17, 11, 2, 'Mise à jour de l\'événement', 'UPDATE'),
(18, 10, 17, 'Vous avez annulé votre participation à Formation Angular', 'CANCELLED'),
(19, 10, 1, 'Vous avez annulé votre participation à Spring Boot Workshop', 'CANCELLED'),
(20, 10, 1, 'Votre participation à Spring Boot Workshop est confirmée', 'CONFIRMATION'),
(21, 17, 17, 'Votre participation à Formation Angular est confirmée', 'CONFIRMATION'),
(22, 10, 1, 'L\'événement \"Spring Boot Workshop\" a été mis à jour.', 'UPDATE'),
(23, 17, 1, 'L\'événement \"Spring Boot Workshop\" a été mis à jour.', 'UPDATE'),
(24, 17, 3, 'Votre participation à Open Source Meetup est confirmée', 'CONFIRMATION'),
(25, 17, 3, 'L\'événement \"Open Source Meetup\" a été mis à jour.', 'UPDATE'),
(26, 17, 17, 'Vous avez annulé votre participation à Formation Angular', 'CANCELLED'),
(27, 17, 17, 'Votre participation à Formation Angular est confirmée', 'CONFIRMATION'),
(28, 17, 17, 'Vous avez annulé votre participation à Formation Angular', 'CANCELLED'),
(29, 17, 17, 'Votre participation à Formation Angular est confirmée', 'CONFIRMATION');

-- --------------------------------------------------------

--
-- Structure de la table `participations`
--

CREATE TABLE `participations` (
  `id` bigint(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `event_id` bigint(20) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `participations`
--

INSERT INTO `participations` (`id`, `user_id`, `event_id`, `status`, `created_at`) VALUES
(1, 17, 1, 'REGISTERED', '2025-12-03 23:14:46'),
(6, 17, 2, 'REGISTERED', '2025-12-04 18:20:41'),
(8, 10, 2, 'REGISTERED', '2025-12-05 17:54:07'),
(16, 10, 1, 'REGISTERED', '2025-12-05 20:27:58'),
(18, 17, 3, 'REGISTERED', '2025-12-05 21:09:36'),
(20, 17, 17, 'REGISTERED', '2025-12-05 22:15:50');

-- --------------------------------------------------------

--
-- Structure de la table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `nom` varchar(255) NOT NULL,
  `prenom` varchar(255) NOT NULL,
  `photo` varchar(255) DEFAULT NULL,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `users`
--

INSERT INTO `users` (`id`, `nom`, `prenom`, `photo`, `username`, `password`, `role`) VALUES
(10, 'Smith', 'Jane', 'jane.jpg', 'janesmith', '123456', 'PARTICIPANT'),
(11, 'Anane', 'Nardjes', 'nardjes.png', 'nerssece', 'soficlef', 'ORGANIZER'),
(17, 'Mostefaoui', 'houda', 'nardjes.png', 'houda', '2004', 'PARTICIPANT');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `event`
--
ALTER TABLE `event`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `event_media`
--
ALTER TABLE `event_media`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `event_id` (`event_id`);

--
-- Index pour la table `notifications`
--
ALTER TABLE `notifications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `event_id` (`event_id`);

--
-- Index pour la table `participations`
--
ALTER TABLE `participations`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `event_id` (`event_id`);

--
-- Index pour la table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `event`
--
ALTER TABLE `event`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT pour la table `event_media`
--
ALTER TABLE `event_media`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `notifications`
--
ALTER TABLE `notifications`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=30;

--
-- AUTO_INCREMENT pour la table `participations`
--
ALTER TABLE `participations`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT pour la table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `notifications`
--
ALTER TABLE `notifications`
  ADD CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Contraintes pour la table `participations`
--
ALTER TABLE `participations`
  ADD CONSTRAINT `participations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
