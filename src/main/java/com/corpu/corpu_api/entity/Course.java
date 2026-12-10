package com.corpu.corpu_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "courses")
public class Course {

    public Course() {
    }

    public Course(Long id, String code, String title,
            Boolean isMandatory, Integer passingScore, Integer validityMonths) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.isMandatory = isMandatory;
        this.passingScore = passingScore;
        this.validityMonths = validityMonths;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private Boolean isMandatory;

    @Column(nullable = false, length = 100)
    private Integer passingScore;

    @Column(nullable = false, length = 100)
    private Integer validityMonths;

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public Boolean getIsMandatory() {
        return isMandatory;
    }

    public Integer getPassingScore() {
        return passingScore;
    }

    public Integer getValidityMonths() {
        return validityMonths;
    }

}
