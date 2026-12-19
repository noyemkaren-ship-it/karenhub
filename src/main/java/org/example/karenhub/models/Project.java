package org.example.karenhub.models;

import jakarta.persistence.*;
import lombok.*;
import org.yaml.snakeyaml.util.EnumUtils;

@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(onlyExplicitlyIncluded = true)
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column( nullable = false, unique = true )
    private String filepath;

    @Column( nullable = false, unique = true)
    private String title;

    @Column( nullable = false, unique = true )
    private String readme;

    @Column( nullable = false )
    private boolean pub;
}
